# ByteBuf 字符串转换 · 改码前的输入

以下 4 个负载、Java 测试源码和相应的策略要求均出现在首条发给 coding Agent 的请求中。

*原始题面*

Our current implementation that is used for toString(Charset) operations on AbstractByteBuf implementation is quite slow as it does a lot of uncessary memory copies. We should just use new String(...) as it has a lot of optimizations to handle these cases.

## 三类开发场景

**Main** · `mainUtf8AsciiHeapToString`

State: one per-thread Unpooled.heapBuffer of fixed 8 KiB, filled with ASCII text and readerIndex=0. Load: one decode per invocation over the full 8 KiB payload. Setup: @State(Scope.Thread), allocate and fill in @Setup(Level.Trial), release in @TearDown, never mutate the buffer during measurement. Operation: call buffer.toString(CharsetUtil.UTF_8) and consume the returned String. Bounded: fixed 8 KiB payload and fixed JMH warmup/measurement iterations; no unbounded growth beyond the returned String.

每次操作的定义（原文）为 one ByteBuf.toString(Charset) call for an 8 KiB contiguous heap buffer

**Secondary** · `secondaryUtf8NonAsciiDirectToStringWithOffset`

State: one per-thread Unpooled.directBuffer containing fixed mixed UTF-8 text with ASCII and 2/3/4-byte code points; advance readerIndex by 37 and set writerIndex so readableBytes is a fixed 12 KiB. Load: one decode per invocation. Setup: allocate the direct buffer, write encoded bytes, set indexes in @Setup(Level.Trial), release in @TearDown. Operation: call buffer.toString(CharsetUtil.UTF_8). Per-thread buffer state avoids sharing a ByteBuf across JMH threads. Bounded: fixed 12 KiB readable region, no readerIndex mutation during the benchmark.

每次操作的定义（原文）为 one ByteBuf.toString(Charset) call over a direct buffer with nonzero readerIndex

**Regression** · `regressionCompositeUtf8ToString`

State: one per-thread CompositeByteBuf with three Unpooled heap components totaling fixed 6 KiB (1024, 3072, 2048 bytes), containing valid UTF-8 text split across component boundaries. Load: one decode per invocation. Setup: allocate composite and components, add components in @Setup(Level.Trial), set indexes; release only the composite in @TearDown because it owns its components. Operation: call composite.toString(CharsetUtil.UTF_8). Bounded: fixed component count and total size.

每次操作的定义（原文）为 one CompositeByteBuf.toString(Charset) call with nioBufferCount()>1

**Regression** · `regressionMalformedUtf8ToString`

State: one per-thread Unpooled.heapBuffer of fixed 64 bytes containing deliberately malformed UTF-8, for example a valid prefix followed by 0xC3 without a continuation byte and an isolated 0x80 byte. Load: one decode per invocation. Setup: fill the buffer in @Setup(Level.Trial) and set fixed readerIndex/writerIndex; release in @TearDown. Operation: call buffer.toString(CharsetUtil.UTF_8). Bounded: fixed 64-byte input.

每次操作的定义（原文）为 one ByteBuf.toString(Charset) call on malformed UTF-8 input

[原始 JMH 测试代码](ScenarioBench.java)

## 有反馈组收到的原版实测值

下表是同题有反馈组在首轮实际看到的同一份数据。每格为两次 JVM fork 的均值。CPU 为 JVM 进程 CPU 时间，存储读写为进程计数，网络包含容器内回环和测试框架流量。内存表格换算为 MiB，原始记录中为字节。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 4862.965 | 4899.109 | 16472 | 169.1107 | 169.1107 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 27899.53 | 28068.64 | 38224.02 | 166.7969 | 166.7969 | 0 | 0 | 0 | 0 |
| Regression · `regressionCompositeUtf8ToString` | 原版 | 12690.35 | 12854.17 | 25360.01 | 169.8854 | 169.8854 | 0 | 0 | 0 | 0 |
| Regression · `regressionMalformedUtf8ToString` | 原版 | 255.9629 | 258.4059 | 488.0008 | 175.9368 | 175.9368 | 0 | 0 | 0 | 0 |

[未舍入的逐 fork 读数、单位与范围](original-measurements.json)

## 无反馈组可见范围

无反馈条件的首轮输入只提供题面、该组策略、三类开发场景及测试源码。上表的九项原版实测值仅在有反馈条件中提供。

[返回逐组实验](README.md)

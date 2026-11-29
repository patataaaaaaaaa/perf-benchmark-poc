# 查询字符串解码 · 改码前的输入

以下 3 个负载、Java 测试源码和相应的策略要求均出现在首条发给 coding Agent 的请求中。

*原始题面*

In Java, it is almost always at least slower to use `ByteBuffer` than `byte[]` without pooling or I/O. `QueryStringDecoder` can use `byte[]` with arguably simpler code.

## 三类开发场景

**Main** · `decodeEscapedFormParameters`

State: @State(Scope.Thread) holds only immutable prebuilt inputs; setup builds one final String formBody of about 1 KiB containing 16 application/x-www-form-urlencoded pairs. One value is a bounded run of 32 consecutive UTF-8 percent escapes (%E2%82%AC repeated) plus a few ASCII and '+' characters; other pairs add short percent escapes and '+'. Load: maxParams=32, so the 16 pairs are below the default limit and parsing is bounded. Operation: each JMH invocation creates a fresh QueryStringDecoder(formBody, CharsetUtil.UTF_8, false, 32) because the decoder caches params and is one-time use, calls parameters(), and consumes the returned map with Blackhole. Ownership/concurrency: the String is immutable/thread-confined; no QueryStringDecoder or Map is shared across benchmark threads. No input generation occurs in the timed loop.

每次操作的定义（原文）为 One construction of QueryStringDecoder plus one parameters() call over the fixed 16-pair form body, returning the complete decoded map.

**Secondary** · `decodeEscapedPathPreservingPlus`

State: @State(Scope.Thread) immutable raw URI String such as /a%20b/%E2%82%AC+c%2Bd?x=1, under 100 chars. Setup: final String only. Load: one bounded path segment with %20, one multibyte %E2%82%AC, a literal '+', and encoded %2B, followed by a small query that path() must not include. Operation: each invocation constructs a fresh QueryStringDecoder(uri, CharsetUtil.UTF_8) with hasPath=true and calls path(); consumes the returned String with Blackhole. Ownership/concurrency: the decoder is per-invocation because path is cached and the class is one-time use; no shared mutable decoder. Strings are immutable per thread.

每次操作的定义（原文）为 One construction of QueryStringDecoder plus one path() decode over the fixed raw URI path.

**Regression** · `decodeComponentNoEscapeFastPath`

State: a static final immutable String input of bounded length, for example 1024 ASCII characters, containing no '%' and no '+'. Setup: one final constant. Load: one escape-free decode per invocation. Operation: call public static QueryStringDecoder.decodeComponent(input, CharsetUtil.UTF_8) and consume the returned String with Blackhole. Ownership/concurrency: the public static method uses only local state; the input string is immutable, and no decoder or buffer is shared between JMH threads. No random input or unbounded loop is used.

每次操作的定义（原文）为 One call to QueryStringDecoder.decodeComponent over a fixed escape-free 1024-character string.

[原始 JMH 测试代码](ScenarioBench.java)

## 有反馈组收到的原版实测值

下表是同题有反馈组在首轮实际看到的同一份数据。每格为两次 JVM fork 的均值。CPU 为 JVM 进程 CPU 时间，存储读写为进程计数，网络包含容器内回环和测试框架流量。内存表格换算为 MiB，原始记录中为字节。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 5268.728 | 5313.277 | 9096.005 | 169.1139 | 169.1139 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 203.3542 | 204.7813 | 352.0002 | 168.707 | 168.707 | 0 | 0 | 0 | 0 |
| Regression | 原版 | 374.6807 | 374.5003 | 0.0003333523 | 50.63216 | 50.63216 | 0 | 0 | 0 | 0 |

[未舍入的逐 fork 读数、单位与范围](original-measurements.json)

## 无反馈组可见范围

无反馈条件的首轮输入只提供题面、该组策略、三类开发场景及测试源码。上表的九项原版实测值仅在有反馈条件中提供。

[返回逐组实验](README.md)

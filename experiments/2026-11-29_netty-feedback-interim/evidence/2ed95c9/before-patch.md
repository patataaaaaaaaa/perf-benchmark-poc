# HPACK 静态表哈希查找 · 改码前的输入

以下 3 个负载、Java 测试源码和相应的策略要求均出现在首条发给 coding Agent 的请求中。

*原始题面*

HpackStaticTable performance can be improved by using a perfect hash function.

## 三类开发场景

**Main** · `benchmarkStaticNameIndexLookup`

State: @State(Scope.Benchmark) holder containing immutable AsciiString[] names with the 61 RFC 7541 Appendix A static-table header names and int[] expectedFirstIndex built independently from the RFC. Benchmark class is placed in io.netty.handler.codec.http2 so it can invoke the supplied package-private static entry point. Setup: cache all AsciiString names and expected first indices once; no mutation after setup. Load: fixed sweep of all 61 names per invocation, @OperationsPerInvocation(61). Logical operation: for each name call HpackStaticTable.getIndex(name), fold the returned index into a local thread-confined long, and consume/return the checksum via Blackhole. Ownership/concurrency: STATIC_TABLE and cached AsciiString instances are read-only shared state; no benchmark state mutation, so the workload is safe for concurrent JMH readers. Bounded to exactly 61 lookups.

每次操作的定义（原文）为 one HpackStaticTable.getIndex(CharSequence name) call; the fixed 61-name sweep is annotated @OperationsPerInvocation(61)

**Secondary** · `benchmarkStaticNameValueIndexLookup`

State: @State(Scope.Benchmark) holder with immutable AsciiString[] names and AsciiString[] values representing all 61 static-table entries exactly, including empty values and duplicate-name entries such as :method GET/POST, :path / and /index.html, :scheme http and https, and all :status values. Setup: prebuild the 61 name/value pairs and their expected exact indices 1..61 from RFC 7541 Appendix A. Load: fixed sweep of all 61 name/value pairs per invocation, @OperationsPerInvocation(61). Logical operation: call HpackStaticTable.getIndexInsensitive(name, value) for each pair, fold returned indices into a local checksum, and consume/return it. Ownership/concurrency: arrays and AsciiString values are immutable after setup and shared read-only across JMH threads; accumulator is thread-local. Bounded to 61 calls.

每次操作的定义（原文）为 one HpackStaticTable.getIndexInsensitive(CharSequence name, CharSequence value) call; the fixed 61-pair sweep is annotated @OperationsPerInvocation(61)

**Regression** · `benchmarkUnknownStaticNameMissLookup`

State: @State(Scope.Benchmark) holder with immutable AsciiString[] unknownNames containing a fixed set of 64 syntactically plausible header names that are not present in the static table, including near-miss names related to static names such as accept-encoding2 and x-netty-bench-0..x-netty-bench-N. Setup: precreate the cached AsciiString unknowns and the constant expected NOT_FOUND result. Load: fixed sweep of all 64 unknown names per invocation, @OperationsPerInvocation(64). Logical operation: call HpackStaticTable.getIndex(name) for each unknown name, fold results into a local checksum, and consume/return it. Ownership/concurrency: unknown-name array and AsciiString instances are immutable after setup and shared read-only; no synchronization or mutation in the benchmark. Bounded to 64 lookups.

每次操作的定义（原文）为 one HpackStaticTable.getIndex(CharSequence name) miss lookup; the fixed 64-name sweep is annotated @OperationsPerInvocation(64)

[原始 JMH 测试代码](ScenarioBench.java)

## 有反馈组收到的原版实测值

下表是同题有反馈组在首轮实际看到的同一份数据。每格为两次 JVM fork 的均值。CPU 为 JVM 进程 CPU 时间，存储读写为进程计数，网络包含容器内回环和测试框架流量。内存表格换算为 MiB，原始记录中为字节。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 9.249927 | 9.303534 | 7.9587e-06 | 55.84961 | 55.91797 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 16.59792 | 16.78356 | 1.431032e-05 | 55.89388 | 55.89388 | 0 | 0 | 0 | 0 |
| Regression | 原版 | 2.190995 | 2.19111 | 1.886749e-06 | 56.19336 | 56.19336 | 0 | 0 | 0 | 0 |

[未舍入的逐 fork 读数、单位与范围](original-measurements.json)

## 无反馈组可见范围

无反馈条件的首轮输入只提供题面、该组策略、三类开发场景及测试源码。上表的九项原版实测值仅在有反馈条件中提供。

[返回逐组实验](README.md)

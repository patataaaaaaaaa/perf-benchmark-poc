# HPACK 顺序扫描 · 改码前的输入

以下 3 个负载、Java 测试源码和相应的策略要求均出现在首条发给 coding Agent 的请求中。

*原始题面*

HPACK static table is organized in a way that fields with the same name are sequential. Which means when doing sequential scan we can short-circuit scan on name mismatch.

## 三类开发场景

**Main** · `encodeStaticEarlyNameMismatch`

Encode one header field ':method' -> 'PUT' through HpackEncoder.encodeHeaders with maxHeaderTableSize forced to 0. The exact static lookup starts at static index 2; after comparing the two ':method' entries it must terminate at the first name mismatch (':path' at index 4) rather than continue scanning the remaining static table. Reuse a thread-local one-entry Http2Headers, one HpackEncoder, and one 64-byte ByteBuf; one encodeHeaders call per invocation.

每次操作的定义（原文）为 one HpackEncoder.encodeHeaders call with exactly one header field

**Secondary** · `encodeStaticRepeatedNameTailMatch`

Encode one header field ':status' -> '500' with maxHeaderTableSize forced to 0. This scans the sequential ':status' group from the first ':status' entry at index 8 through index 14 and must return the exact match at index 14. The short-circuit must stop only on a name mismatch, not after the first same-name entry with a different value.

每次操作的定义（原文）为 one HpackEncoder.encodeHeaders call with exactly one header field

**Regression** · `encodeDynamicExactStaticMatchNoTableMutation`

Encode one header field ':method' -> 'GET' with the default maxHeaderTableSize of 4096 through HpackEncoder.encodeHeaders. The dynamic table starts empty. The exact static match at index 2 must produce an indexed representation and must not insert into the dynamic table or fall back to a literal encoding.

每次操作的定义（原文）为 one HpackEncoder.encodeHeaders call with exactly one header field

[原始 JMH 测试代码](ScenarioBench.java)

## 有反馈组收到的原版实测值

下表是同题有反馈组在首轮实际看到的同一份数据。每格为两次 JVM fork 的均值。CPU 为 JVM 进程 CPU 时间，存储读写为进程计数，网络包含容器内回环和测试框架流量。内存表格换算为 MiB，原始记录中为字节。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 166.5428 | 166.8982 | 0.0001432449 | 68.3724 | 68.67839 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 93.15413 | 93.64873 | 24.00008 | 117.0866 | 117.0866 | 0 | 0 | 0 | 0 |
| Regression | 原版 | 44.21712 | 44.49351 | 48.00004 | 165.8796 | 165.8796 | 0 | 0 | 0 | 0 |

[未舍入的逐 fork 读数、单位与范围](original-measurements.json)

## 无反馈组可见范围

无反馈条件的首轮输入只提供题面、该组策略、三类开发场景及测试源码。上表的九项原版实测值仅在有反馈条件中提供。

[返回逐组实验](README.md)

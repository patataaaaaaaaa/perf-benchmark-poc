# HTTP 日期解析 · 改码前的输入

以下 3 个负载、Java 测试源码和相应的策略要求均出现在首条发给 coding Agent 的请求中。

*原始题面*

DateFormatter.tryParseMonth is not very effective

## 三类开发场景

**Main** · `parseHttpDateDecember`

Parse a valid RFC1123 Date header whose month token is Dec, the last branch in tryParseMonth. Repeated parsing stresses the sequential Jan..Dec month matching path that the issue reports as ineffective.

每次操作的定义（原文）为 one DateFormatter.parseHttpDate(CharSequence) call over the fixed Dec date string

**Secondary** · `parseHttpDateAsciiFebruaryRange`

Parse the same kind of header through parseHttpDate(CharSequence,int,int) using an AsciiString slice with non-zero array offset and a mixed-case early month token fEb. This covers case-insensitive month matching on a different CharSequence implementation and an early month branch.

每次操作的定义（原文）为 one DateFormatter.parseHttpDate(CharSequence,int,int) call over the fixed AsciiString slice

**Regression** · `parseHttpDateInvalidMonthRejected`

Parse a date with a three-character non-month token Xxx in the month position. This forces tryParseMonth through all 12 failed matchMonth calls and then false, guarding against a month-matching optimization that broadens or misroutes matches and accepts malformed headers.

每次操作的定义（原文）为 one DateFormatter.parseHttpDate(CharSequence) call over the fixed invalid-month date string

[原始 JMH 测试代码](ScenarioBench.java)

## 有反馈组收到的原版实测值

下表是同题有反馈组在首轮实际看到的同一份数据。每格为两次 JVM fork 的均值。CPU 为 JVM 进程 CPU 时间，存储读写为进程计数，网络包含容器内回环和测试框架流量。内存表格换算为 MiB，原始记录中为字节。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 218.1775 | 219.4577 | 24.0002 | 141.8802 | 141.8802 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 179.5054 | 179.891 | 24.00017 | 143.5124 | 143.5124 | 0 | 0 | 0 | 0 |
| Regression | 原版 | 171.2891 | 171.4943 | 0.0001471955 | 66.07031 | 66.07031 | 0 | 0 | 0 | 0 |

[未舍入的逐 fork 读数、单位与范围](original-measurements.json)

## 无反馈组可见范围

无反馈条件的首轮输入只提供题面、该组策略、三类开发场景及测试源码。上表的九项原版实测值仅在有反馈条件中提供。

[返回逐组实验](README.md)

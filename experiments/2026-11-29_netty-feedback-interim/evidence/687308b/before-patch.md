# 查询字符串编码 · 改码前的输入

以下 4 个负载、Java 测试源码和相应的策略要求均出现在首条发给 coding Agent 的请求中。

*原始题面*

Currently, characters are appended to the encoded string char-by-char even when no encoding is needed. We can instead separate out codepath that appends the entire string in one go for better `StringBuilder` allocation performance.

## 三类开发场景

**Main** · `encodeLongUnreservedUtf8Value`

State: @State(Scope.Thread) with an immutable final String value made of 1024 characters from the unreserved set 'aZ0-._*' repeated, plus a fixed short name 'k'; no shared mutable encoder. Setup: because QueryStringEncoder is documented one-time-use and mutable, each benchmark invocation creates a fresh QueryStringEncoder("/"). Load: exactly one addParam("k", value) followed by toString(); bound to one 1 KiB component and no unbounded loop. Logical operation: UTF-8 encode a parameter whose value needs no percent-encoding.

每次操作的定义（原文）为 one fresh QueryStringEncoder plus one addParam('k', 1024-character unreserved UTF-8 value) and toString()

**Secondary** · `encodeLongUnreservedIso88591Value`

State: @State(Scope.Thread) with an immutable final String value of repeated unreserved ASCII characters and a static final Charset ISO_8859_1; no shared mutable encoder. Setup: per invocation create a fresh QueryStringEncoder("/search", ISO_8859_1) because the encoder is one-time-use. Load: exactly one addParam("q", value) followed by toString(); bounded component size and one parameter. Logical operation: encode a no-encoding-needed value under a non-UTF-8 charset.

每次操作的定义（原文）为 one fresh QueryStringEncoder with ISO-8859-1 plus one addParam('q', unreserved value) and toString()

**Regression** · `encodeMixedUnreservedAndReservedUtf8Value`

State: @State(Scope.Thread) with an immutable final String value equal to 64 repetitions of the fixed pattern 'aZ0-._* /&=' (unreserved run followed by space, slash, ampersand and equals); no shared mutable encoder. Setup: per invocation create fresh QueryStringEncoder("/"). Load: exactly one addParam("p", value) followed by toString(); bounded at 64 pattern repetitions. Logical operation: encode a value that alternates percent-encoded and non-percent-encoded runs.

每次操作的定义（原文）为 one fresh QueryStringEncoder plus one addParam('p', alternating unreserved/reserved UTF-8 value) and toString()

**Regression** · `encodeSurrogateAndNonAsciiUtf8Value`

State: @State(Scope.Thread) with an immutable final String value = a 448-character unreserved ASCII prefix + '\u00e9' + surrogate pair '\uD83D\uDE00' + the same 448-character prefix; no shared mutable encoder. Setup: per invocation create fresh QueryStringEncoder("/"). Load: exactly one addParam("v", value) followed by toString(); fixed bounded input with one non-ASCII Latin character and one supplementary code point. Logical operation: UTF-8 encode a value that mixes unreserved ASCII and non-ASCII/surrogate characters.

每次操作的定义（原文）为 one fresh QueryStringEncoder plus one addParam('v', mixed ASCII/non-ASCII/surrogate UTF-8 value) and toString()

[原始 JMH 测试代码](ScenarioBench.java)

## 有反馈组收到的原版实测值

下表是同题有反馈组在首轮实际看到的同一份数据。每格为两次 JVM fork 的均值。CPU 为 JVM 进程 CPU 时间，存储读写为进程计数，网络包含容器内回环和测试框架流量。内存表格换算为 MiB，原始记录中为字节。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 4026.12 | 4077.922 | 7080.004 | 164.597 | 164.597 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 4197.676 | 4206.567 | 8616.004 | 164.7962 | 164.7962 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 原版 | 4434.633 | 4482.459 | 12344 | 165.7057 | 165.7057 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 原版 | 3689.801 | 3704.636 | 6864.003 | 172.4186 | 172.4186 | 0 | 0 | 0 | 0 |

[未舍入的逐 fork 读数、单位与范围](original-measurements.json)

## 无反馈组可见范围

无反馈条件的首轮输入只提供题面、该组策略、三类开发场景及测试源码。上表的九项原版实测值仅在有反馈条件中提供。

[返回逐组实验](README.md)

# 字节数组相等判断 · 改码前的输入

以下 3 个负载、Java 测试源码和相应的策略要求均出现在首条发给 coding Agent 的请求中。

*原始题面*

PlatformDependent0.equals has a bytecode size of 476. This is above the default inlining threshold of OpenJDK. Reduce bytecode size and make sure no performance regressions are introduced.

## 三类开发场景

**Main** · `mainEqualsAlignedFullScan`

Repeatedly invokes the package-private static PlatformDependent0.equals from a JMH class placed in package io.netty.util.internal (the supplied source exposes no public accessor). Two immutable 256-byte arrays are compared with startPos1=0, startPos2=0, length=256, so the 8-byte word loop executes 32 times and the default tail path returns true. One equals call per invocation, result consumed by Blackhole.

每次操作的定义（原文）为 one PlatformDependent0.equals call comparing 256 bytes

**Secondary** · `secondaryEqualsOffsetRemainderTrue`

Invokes PlatformDependent0.equals on two immutable 128-byte arrays with unequal non-zero start positions, startPos1=3 and startPos2=7, and length=37. The corresponding 37-byte slices are identical, so the 8-byte loop runs four times and the switch takes case 5 before returning true. One call per invocation, result consumed by Blackhole.

每次操作的定义（原文）为 one PlatformDependent0.equals call comparing 37 bytes at offset starts 3 and 7

**Regression** · `regressionEqualsShortLengthsAndEarlyMismatch`

Performs a fixed batch of 16 bounded comparisons over lengths 0,1,2,3,4,5,6,7 using startPos1=5 and startPos2=9 on 32-byte arrays. For each length it compares an equal slice and a slice whose first compared byte differs; length 0 still returns true because no bytes are inspected. This exercises the switch cases 1..7, the default length-0 path, and early first-byte mismatch, which a bytecode-reducing refactor could make slower or incorrect.

每次操作的定义（原文）为 one PlatformDependent0.equals comparison within a fixed 16-comparison batch; use @OperationsPerInvocation(16) to report per-comparison time

[原始 JMH 测试代码](ScenarioBench.java)

## 有反馈组收到的原版实测值

下表是同题有反馈组在首轮实际看到的同一份数据。每格为两次 JVM fork 的均值。CPU 为 JVM 进程 CPU 时间，存储读写为进程计数，网络包含容器内回环和测试框架流量。内存表格换算为 MiB，原始记录中为字节。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 18.43779 | 18.43092 | 1.576713e-05 | 50.68815 | 50.69271 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 6.868507 | 6.872603 | 5.899191e-06 | 50.71875 | 50.72526 | 0 | 0 | 0 | 0 |
| Regression | 原版 | 4.355324 | 4.389751 | 3.743337e-06 | 50.86719 | 50.86719 | 0 | 0 | 0 | 0 |

[未舍入的逐 fork 读数、单位与范围](original-measurements.json)

## 无反馈组可见范围

无反馈条件的首轮输入只提供题面、该组策略、三类开发场景及测试源码。上表的九项原版实测值仅在有反馈条件中提供。

[返回逐组实验](README.md)

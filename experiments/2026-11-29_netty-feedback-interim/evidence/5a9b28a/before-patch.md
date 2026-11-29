# Recycler 队首取对象 · 改码前的输入

以下 3 个负载、Java 测试源码和相应的策略要求均出现在首条发给 coding Agent 的请求中。

*原始题面*

Calling ArrayDeque::pollFirst is inefficient.

## 三类开发场景

**Main** · `mainScenario`

Use a custom public Recycler<Pooled> subclass constructed with maxCapacityPerThread=64, ratio=1, chunkSize=16. Setup on the JMH worker calls get() once, immediately recycles that object through its public Handle.recycle(), and leaves exactly one handle queued. The timed bounded loop performs 10000 operation units on the same worker: obtain one object with get(), then recycle that same object through its Handle.recycle(). The pool never holds more than one object and no extra threads are used.

每次操作的定义（原文）为 one get() followed by Handle.recycle() of the sole pooled instance on the owning JMH worker

**Secondary** · `secondaryScenario`

Use the same Recycler(64, 1, 16) on the JMH worker. Setup calls get() 16 times while retaining all objects, then recycles all 16 through their public Handle.recycle(); this creates 16 distinct handles and leaves 16 queue_offers in the MPSC queue. The timed bounded loop performs 500 batch units: in each unit call get() 16 times and retain the objects, then recycle all 16. The first get of a batch drains up to chunkSize=16 handles into batch; the remaining gets take from the non-empty batch without another drain. No extra threads are used.

每次操作的定义（原文）为 one batch of 16 get() calls followed by recycling the same 16 handles

**Regression** · `regressionScenario`

Use a fresh Recycler(64, 1, 16) on the JMH worker with no prior get, no prior recycle, and no setup objects. The timed bounded loop performs 10000 operation units, each a single get() with the returned object consumed but never recycled. Ratio=1 forces a fresh DefaultHandle on each empty claim, so every unit follows the empty-batch path and produces a new object; no queue offers occur in this workload.

每次操作的定义（原文）为 one get() from an empty Recycler with no prior recycle

[原始 JMH 测试代码](ScenarioBench.java)

## 有反馈组收到的原版实测值

下表是同题有反馈组在首轮实际看到的同一份数据。每格为两次 JVM fork 的均值。CPU 为 JVM 进程 CPU 时间，存储读写为进程计数，网络包含容器内回环和测试框架流量。内存表格换算为 MiB，原始记录中为字节。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 24.13392 | 24.26844 | 2.467511e-05 | 54.20312 | 54.20312 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 507.1235 | 512.666 | 88.00056 | 138.485 | 138.485 | 0 | 0 | 0 | 0 |
| Regression | 原版 | 13.24378 | 13.36939 | 40.00001 | 166.4375 | 166.4375 | 0 | 0 | 0 | 0 |

[未舍入的逐 fork 读数、单位与范围](original-measurements.json)

## 无反馈组可见范围

无反馈条件的首轮输入只提供题面、该组策略、三类开发场景及测试源码。上表的九项原版实测值仅在有反馈条件中提供。

[返回逐组实验](README.md)

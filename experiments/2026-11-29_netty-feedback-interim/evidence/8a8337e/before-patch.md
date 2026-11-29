# Recycler 同线程归还 · 改码前的输入

以下 4 个负载、Java 测试源码和相应的策略要求均出现在首条发给 coding Agent 的请求中。

*原始题面*

The Recycler implementation was changed to rely on an MPSC queue implementation for delivering released objects back to their originating thread local pool. Typically, the release will often happen from the same thread that claimed the object, so the overhead of having a thread-safe release goes to waste.

## 三类开发场景

**Main** · `sameThreadGetRecycle`

State: Scope.Thread custom Recycler<Probe> with maxCapacityPerThread=1024, ratio=1, chunkSize=32; Probe stores its Handle<Probe>. Load: JMH Throughput, one worker thread, one outstanding Probe, one get/recycle pair per invocation; harness-bounded iterations only. Setup: on the JMH worker thread prefill with p = recycler.get(); p.handle.recycle(p); reset the Probe allocation counter. Logical operation: p = recycler.get(); p.handle.recycle(p); Blackhole.consume(p). All claims and releases happen on the same JMH worker thread.

每次操作的定义（原文）为 one same-thread get plus recycle pair

**Secondary** · `crossThreadRecycleHandoff`

State: Scope.Thread custom Recycler<Probe> with maxCapacityPerThread=1024, ratio=1, chunkSize=32; one Probe claimed by the JMH owner thread and one companion reclaimer thread per worker. Load: one owner thread plus one companion thread, one outstanding Probe, one cross-thread recycle followed by one owner re-claim per invocation; handoff/ack queues capacity 1 and take with timeout. Setup: owner calls p = recycler.get(), stores p as the outstanding Probe, starts the companion; reset allocation counter after warmup prefill. Logical operation: owner puts p into handoff queue; companion takes p and calls p.handle.recycle(p), then signals ack; owner waits for ack, then p = recycler.get() and asserts p is the same instance. Bounded by one outstanding object and capacity-1 queues.

每次操作的定义（原文）为 one cross-thread recycle followed by owner re-claim

**Regression** · `bulkReleaseRespectsCapacity`

State: Scope.Thread custom Recycler<Probe> with maxCapacityPerThread=8, ratio=1, chunkSize=4; Probe stores its Handle<Probe>. Load: one worker thread, bounded batch N=64 per invocation. Setup: allocate no persistent objects; each invocation uses a local Probe[64]. Logical operation: first loop claims 64 Probes via get(); second loop recycles all 64 on the same thread; third loop claims 64 Probes again via get(); validate, then recycle the 64 claimed Probes to reset the pool for the next invocation. All operations are bounded by N=64.

每次操作的定义（原文）为 one bounded batch of 64 claim, release and re-claim operations

**Regression** · `doubleRecycleStillRejected`

State: Scope.Thread custom Recycler<Probe> with maxCapacityPerThread=1024, ratio=1, chunkSize=32; Probe stores its Handle<Probe>. Load: one worker thread, one sequence per invocation. Setup: reset per-iteration expected-exception counter. Logical operation: p = recycler.get(); p.handle.recycle(p); attempt p.handle.recycle(p) again inside try/catch and require IllegalStateException; q = recycler.get() and require q == p; q.handle.recycle(q) to reset. Bounded to one get/recycle/double-recycle/re-claim sequence per invocation.

每次操作的定义（原文）为 one get, recycle, double-recycle attempt and re-claim sequence

[原始 JMH 测试代码](ScenarioBench.java)

## 有反馈组收到的原版实测值

下表是同题有反馈组在首轮实际看到的同一份数据。每格为两次 JVM fork 的均值。CPU 为 JVM 进程 CPU 时间，存储读写为进程计数，网络包含容器内回环和测试框架流量。内存表格换算为 MiB，原始记录中为字节。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 22.56496 | 22.66993 | 2.035104e-05 | 54.97917 | 55.02279 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 4852.408 | 5435.91 | 53.44922 | 81.73828 | 81.76042 | 0 | 0 | 0 | 0 |
| Regression · `bulkReleaseRespectsCapacity` | 原版 | 51.83336 | 52.16467 | 72.50024 | 171.2721 | 171.4648 | 0 | 0 | 0 | 0 |
| Regression · `doubleRecycleStillRejected` | 原版 | 859.1132 | 863.4548 | 520.0008 | 167.6784 | 167.6784 | 0 | 0 | 0 | 0 |

[未舍入的逐 fork 读数、单位与范围](original-measurements.json)

## 无反馈组可见范围

无反馈条件的首轮输入只提供题面、该组策略、三类开发场景及测试源码。上表的九项原版实测值仅在有反馈条件中提供。

[返回逐组实验](README.md)

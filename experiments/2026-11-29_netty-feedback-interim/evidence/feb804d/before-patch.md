# 跨线程提交定时任务 · 改码前的输入

以下 4 个负载、Java 测试源码和相应的策略要求均出现在首条发给 coding Agent 的请求中。

*原始题面*

Currently when future tasks are scheduled via EventExecutors from a different thread, at least two allocations are performed - the ScheduledFutureTask wrapping the to-be-run task, and a Runnable wrapping the action to add to the scheduled task priority queue. The latter can be avoided by incorporating this logic into the former.

## 三类开发场景

**Main** · `benchmarkScheduleRunnableExternalThread`

State: one test AbstractScheduledEventExecutor with a single event-loop thread; the JMH worker thread is never the event-loop thread. Setup: create the executor and start its event loop in @Setup(Trial); pre-create one shared no-op Runnable and an AtomicInteger run counter; event loop polls/runs due tasks. Load: each @Benchmark invocation submits exactly 256 tasks with 0 ns delay and Blackhole.consume's each returned ScheduledFuture; untimed @TearDown(Invocation) waits for run count to reach 256, drains, validates, and resets. Logical operation: from the JMH thread call executor.schedule(noopRunnable, 0, TimeUnit.NANOSECONDS) and consume the future. Bounded to 256 schedules per invocation; no unbounded queue growth.

每次操作的定义（原文）为 one schedule(Runnable, 0, TimeUnit.NANOSECONDS) call from a non-event-loop thread

**Secondary** · `benchmarkScheduleCallableExternalThread`

State: same single-event-loop test executor; JMH worker submits from outside the event loop. Setup: pre-create an array of 256 Callable<Integer> instances returning their index so Callable allocation is outside the timed path; event loop drains due tasks. Load: each @Benchmark invocation schedules 256 pre-created Callables with a small mix of delays (0 and 1 ms, based on index) and Blackhole.consume's the returned ScheduledFuture; untimed @TearDown(Invocation) waits for completion and validates values. Logical operation: call executor.schedule(callable, delay, TimeUnit.MILLISECONDS) from the JMH thread. Bounded to 256 schedules per invocation.

每次操作的定义（原文）为 one schedule(Callable, delay, TimeUnit.MILLISECONDS) call from a non-event-loop thread

**Regression** · `benchmarkScheduleThenCancelExternalThread`

State: same single-event-loop test executor; JMH worker thread schedules and cancels from outside the event loop. Setup: pre-create 256 no-op Runnables and an AtomicInteger run counter; event loop drains queued operations. Load: each @Benchmark invocation performs 256 schedule-then-cancel pairs; for each pair call future = executor.schedule(noopRunnable, 1, TimeUnit.SECONDS), then immediately future.cancel(false), and Blackhole.consume(future); untimed @TearDown(Invocation) waits for add/remove operations to drain. Logical operation: one schedule followed immediately by one cancel from a non-event-loop thread. Bounded to 256 pairs per invocation.

每次操作的定义（原文）为 one schedule-then-cancel pair from a non-event-loop thread

**Regression** · `benchmarkScheduleRunnableEventLoopThread`

State: same single-event-loop test executor; the JMH worker submits one pre-created batch Runnable to the event loop, and the batch body calls schedule from inside the event loop. Setup: pre-create the batch Runnable and CountDownLatch; event loop drains due tasks. Load: each @Benchmark invocation executes the batch Runnable, which makes exactly 256 executor.schedule(noopRunnable, 0, TimeUnit.NANOSECONDS) calls on the event-loop thread; JMH waits on the latch and consumes the last future; validation occurs untimed after the batch. Logical operation: one schedule(Runnable, 0, TimeUnit.NANOSECONDS) call made while inEventLoop() is true. Bounded to 256 in-event-loop schedules per invocation.

每次操作的定义（原文）为 one schedule(Runnable, 0, TimeUnit.NANOSECONDS) call made on the event-loop thread

[原始 JMH 测试代码](ScenarioBench.java)

## 有反馈组收到的原版实测值

下表是同题有反馈组在首轮实际看到的同一份数据。每格为两次 JVM fork 的均值。CPU 为 JVM 进程 CPU 时间，存储读写为进程计数，网络包含容器内回环和测试框架流量。内存表格换算为 MiB，原始记录中为字节。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 185.1423 | 527.3839 | 112.7984 | 161.5306 | 161.5553 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 643.8354 | 1969.714 | 118.5684 | 98.44271 | 98.46745 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 原版 | 386.9333 | 798.8758 | 162.2014 | 157.5736 | 157.5983 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 原版 | 49.76988 | 441.2248 | 43.55431 | 160.5449 | 160.5723 | 0 | 0 | 0 | 0 |

[未舍入的逐 fork 读数、单位与范围](original-measurements.json)

## 无反馈组可见范围

无反馈条件的首轮输入只提供题面、该组策略、三类开发场景及测试源码。上表的九项原版实测值仅在有反馈条件中提供。

[返回逐组实验](README.md)

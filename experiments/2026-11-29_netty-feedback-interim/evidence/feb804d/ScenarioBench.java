package io.netty.util.concurrent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.TearDown;
import org.openjdk.jmh.infra.Blackhole;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@OperationsPerInvocation(ScenarioBench.BATCH)
public class ScenarioBench {
    static final int BATCH = 256;
    private static final long TIMEOUT_SECONDS = 5;
    private static final long TIMEOUT_MILLIS = 5000;

    private TestScheduledExecutor executor;
    private BatchState batch;
    private EventLoopBatch eventLoopBatch;

    @Setup(Level.Trial)
    public void setup() {
        executor = new TestScheduledExecutor();
        executor.start();
        batch = new BatchState();
        eventLoopBatch = new EventLoopBatch(executor);
    }

    @TearDown(Level.Invocation)
    public void validateInvocation() throws Exception {
        if (batch != null && batch.active) {
            validateBatch();
        }
        if (eventLoopBatch != null && eventLoopBatch.active) {
            validateEventLoopBatch();
        }
    }

    @TearDown(Level.Trial)
    public void tearDown() {
        if (executor != null) {
            executor.close();
        }
    }

    @Benchmark
    public void benchmarkScheduleRunnableExternalThread(Blackhole bh) {
        BatchState b = batch;
        b.reset(0);
        for (int i = 0; i < BATCH; i++) {
            ScheduledFuture<?> f = executor.schedule(b.noop, 0, TimeUnit.NANOSECONDS);
            b.futures.add(f);
            bh.consume(f);
        }
    }

    @Benchmark
    public void benchmarkScheduleCallableExternalThread(Blackhole bh) {
        BatchState b = batch;
        b.reset(1);
        for (int i = 0; i < BATCH; i++) {
            int delay = i & 1;
            ScheduledFuture<?> f = executor.schedule(b.callables[i], delay, TimeUnit.MILLISECONDS);
            b.futures.add(f);
            bh.consume(f);
        }
    }

    @Benchmark
    public void benchmarkScheduleThenCancelExternalThread(Blackhole bh) {
        BatchState b = batch;
        b.reset(2);
        for (int i = 0; i < BATCH; i++) {
            ScheduledFuture<?> f = executor.schedule(b.noop, 1, TimeUnit.SECONDS);
            b.cancelResults[i] = f.cancel(false);
            b.futures.add(f);
            bh.consume(f);
        }
    }

    @Benchmark
    public void benchmarkScheduleRunnableEventLoopThread(Blackhole bh) throws InterruptedException {
        EventLoopBatch b = eventLoopBatch;
        b.reset();
        executor.execute(b);
        b.signal.await(TIMEOUT_MILLIS);
        if (b.error != null) {
            throw new AssertionError("event loop batch failed", b.error);
        }
        bh.consume(b.lastFuture);
    }

    private void validateBatch() throws Exception {
        BatchState b = batch;
        try {
            if (b.mode == 2) {
                for (int i = 0; i < BATCH; i++) {
                    if (!b.cancelResults[i]) {
                        throw new AssertionError("cancel returned false at " + i);
                    }
                    ScheduledFuture<?> f = b.futures.get(i);
                    if (f == null) {
                        throw new AssertionError("null future at " + i);
                    }
                    if (!f.isCancelled()) {
                        throw new AssertionError("future not cancelled at " + i);
                    }
                }
                executor.awaitQuiescence();
                if (b.completed.get() != 0) {
                    throw new AssertionError("cancelled task ran");
                }
            } else {
                for (int i = 0; i < BATCH; i++) {
                    ScheduledFuture<?> f = b.futures.get(i);
                    if (f == null) {
                        throw new AssertionError("null future at " + i);
                    }
                    Object value = f.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                    if (b.mode == 1) {
                        if (!(value instanceof Integer) || ((Integer) value).intValue() != i) {
                            throw new AssertionError("wrong callable result at " + i + ": " + value);
                        }
                    } else if (value != null) {
                        throw new AssertionError("unexpected runnable result at " + i);
                    }
                }
                if (b.completed.get() != BATCH) {
                    throw new AssertionError("completed=" + b.completed.get());
                }
                executor.awaitQuiescence();
            }
            if (!executor.isScheduledQueueEmpty()) {
                throw new AssertionError("scheduled queue not empty");
            }
        } catch (Throwable t) {
            throw new AssertionError("validation failed", t);
        } finally {
            b.active = false;
        }
    }

    private void validateEventLoopBatch() throws Exception {
        EventLoopBatch b = eventLoopBatch;
        try {
            if (b.error != null) {
                throw new AssertionError("batch error", b.error);
            }
            for (int i = 0; i < BATCH; i++) {
                ScheduledFuture<?> f = b.futures[i];
                if (f == null) {
                    throw new AssertionError("null future at " + i);
                }
                Object value = f.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                if (value != null) {
                    throw new AssertionError("unexpected result at " + i);
                }
            }
            if (b.completed.get() != BATCH) {
                throw new AssertionError("completed=" + b.completed.get());
            }
            executor.awaitQuiescence();
            if (!executor.isScheduledQueueEmpty()) {
                throw new AssertionError("scheduled queue not empty");
            }
        } catch (Throwable t) {
            throw new AssertionError("event-loop validation failed", t);
        } finally {
            b.active = false;
        }
    }

    static final class BatchState {
        final List<ScheduledFuture<?>> futures = new ArrayList<ScheduledFuture<?>>(BATCH);
        final boolean[] cancelResults = new boolean[BATCH];
        final AtomicInteger completed = new AtomicInteger();
        final Callable<Integer>[] callables;
        final Runnable noop = new Runnable() {
            @Override
            public void run() {
                completed.incrementAndGet();
            }
        };
        int mode;
        boolean active;

        @SuppressWarnings("unchecked")
        BatchState() {
            callables = (Callable<Integer>[]) new Callable<?>[BATCH];
            for (int i = 0; i < BATCH; i++) {
                final int idx = i;
                callables[i] = new Callable<Integer>() {
                    @Override
                    public Integer call() {
                        completed.incrementAndGet();
                        return Integer.valueOf(idx);
                    }
                };
            }
        }

        void reset(int mode) {
            this.mode = mode;
            futures.clear();
            completed.set(0);
            active = true;
        }
    }

    static final class EventLoopBatch implements Runnable {
        private final TestScheduledExecutor executor;
        final ScheduledFuture<?>[] futures = new ScheduledFuture<?>[BATCH];
        final AtomicInteger completed = new AtomicInteger();
        final Runnable noop = new Runnable() {
            @Override
            public void run() {
                completed.incrementAndGet();
            }
        };
        final BatchSignal signal = new BatchSignal();
        volatile Throwable error;
        volatile ScheduledFuture<?> lastFuture;
        boolean active;

        EventLoopBatch(TestScheduledExecutor executor) {
            this.executor = executor;
        }

        void reset() {
            for (int i = 0; i < BATCH; i++) {
                futures[i] = null;
            }
            completed.set(0);
            error = null;
            lastFuture = null;
            active = true;
            signal.reset();
        }

        @Override
        public void run() {
            try {
                ScheduledFuture<?> last = null;
                for (int i = 0; i < BATCH; i++) {
                    last = executor.schedule(noop, 0, TimeUnit.NANOSECONDS);
                    futures[i] = last;
                }
                lastFuture = last;
            } catch (Throwable t) {
                error = t;
            } finally {
                signal.complete();
            }
        }
    }

    static final class BatchSignal {
        private boolean done;

        synchronized void reset() {
            done = false;
        }

        synchronized void complete() {
            done = true;
            notifyAll();
        }

        synchronized void await(long timeoutMillis) throws InterruptedException {
            long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMillis);
            while (!done) {
                long remaining = deadline - System.nanoTime();
                if (remaining <= 0) {
                    throw new AssertionError("batch timed out");
                }
                long millis = TimeUnit.NANOSECONDS.toMillis(remaining);
                if (millis <= 0) {
                    millis = 1;
                }
                wait(millis);
            }
        }
    }

    static final class TestScheduledExecutor extends AbstractScheduledEventExecutor {

        @Override
        public boolean isShuttingDown() { return isShutdown(); }

        private final BlockingQueue<Runnable> tasks = new LinkedBlockingQueue<Runnable>();
        private final CountDownLatch started = new CountDownLatch(1);
        private final AtomicReference<Throwable> failure = new AtomicReference<Throwable>();
        private final DefaultPromise<Object> termination = new DefaultPromise<Object>(this);
        private volatile Thread loopThread;
        private volatile boolean running = true;

        void start() {
            Thread t = new Thread(new Runnable() {
                @Override
                public void run() {
                    loop();
                }
            }, "bench-scenario-executor");
            t.setDaemon(true);
            loopThread = t;
            t.start();
            try {
                if (!started.await(5, TimeUnit.SECONDS)) {
                    throw new AssertionError("executor start timeout");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new AssertionError(e);
            }
        }

        @Override
        public void execute(Runnable command) {
            if (command == null) {
                throw new NullPointerException("command");
            }
            if (running) {
                tasks.add(command);
            }
        }

        @Override
        public void lazyExecute(Runnable task) {
            execute(task);
        }

        @Override
        public boolean inEventLoop(Thread thread) {
            return thread == loopThread;
        }

        @Override
        public void shutdown() {
            running = false;
            tasks.add(new Runnable() {
                @Override
                public void run() {
                }
            });
        }

        @Override
        public List<Runnable> shutdownNow() {
            running = false;
            List<Runnable> drained = new ArrayList<Runnable>();
            tasks.drainTo(drained);
            Thread t = loopThread;
            if (t != null) {
                t.interrupt();
            }
            return drained;
        }

        @Override
        public boolean isShutdown() {
            return !running;
        }

        @Override
        public boolean isTerminated() {
            return !running && (loopThread == null || !loopThread.isAlive());
        }

        @Override
        public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
            Thread t = loopThread;
            if (t == null) {
                return true;
            }
            t.join(unit.toMillis(timeout));
            return !t.isAlive();
        }

        @Override
        public Future<?> shutdownGracefully() {
            shutdown();
            return termination;
        }

        @Override
        public Future<?> shutdownGracefully(long quietPeriod, long timeout, TimeUnit unit) {
            shutdown();
            return termination;
        }

        @Override
        public Future<?> terminationFuture() {
            return termination;
        }

        void close() {
            running = false;
            tasks.add(new Runnable() {
                @Override
                public void run() {
                }
            });
            Thread t = loopThread;
            if (t != null) {
                try {
                    t.join(5000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                if (t.isAlive()) {
                    t.interrupt();
                }
            }
        }

        private void loop() {
            started.countDown();
            try {
                while (running) {
                    long delay = nextScheduledTaskNano();
                    if (delay == 0) {
                        Runnable task = pollScheduledTask();
                        if (task != null) {
                            runTask(task);
                            continue;
                        }
                    } else if (delay > 0) {
                        Runnable task = tasks.poll(delay, TimeUnit.NANOSECONDS);
                        if (task != null) {
                            runTask(task);
                        }
                        continue;
                    } else {
                        Runnable task = tasks.poll(10, TimeUnit.MILLISECONDS);
                        if (task != null) {
                            runTask(task);
                        }
                        continue;
                    }
                }
            } catch (InterruptedException e) {
                // exit
            } catch (Throwable t) {
                failure.compareAndSet(null, t);
            } finally {
                termination.trySuccess(null);
            }
        }

        private void runTask(Runnable task) {
            try {
                task.run();
            } catch (Throwable t) {
                failure.compareAndSet(null, t);
            }
        }

        void awaitQuiescence() {
            final CountDownLatch latch = new CountDownLatch(1);
            tasks.add(new Runnable() {
                @Override
                public void run() {
                    latch.countDown();
                }
            });
            try {
                if (!latch.await(5, TimeUnit.SECONDS)) {
                    throw new AssertionError("quiescence timeout");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new AssertionError(e);
            }
            Throwable t = failure.get();
            if (t != null) {
                throw new AssertionError("event loop failure", t);
            }
        }

        boolean isScheduledQueueEmpty() {
            return nextScheduledTaskNano() == -1;
        }
    }
}

package io.netty.util;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.IdentityHashMap;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class ScenarioBench {

    public static final class Probe {
        public final Recycler.Handle<Probe> handle;
        public Probe(Recycler.Handle<Probe> handle) {
            this.handle = handle;
        }
    }

    private static final class TestRecycler extends Recycler<Probe> {
        private final AtomicInteger allocations;
        TestRecycler(int maxCapacity, int ratio, int chunkSize, AtomicInteger allocations) {
            super(maxCapacity, ratio, chunkSize);
            this.allocations = allocations;
        }
        @Override
        protected Probe newObject(Recycler.Handle<Probe> handle) {
            allocations.incrementAndGet();
            return new Probe(handle);
        }
    }

    @State(Scope.Thread)
    public static class SameThreadState {
        TestRecycler recycler;
        Probe p;
        AtomicInteger allocations;

        @Setup(Level.Trial)
        public void setupTrial() {
            allocations = new AtomicInteger();
            recycler = new TestRecycler(1024, 1, 32, allocations);
            p = recycler.get();
            p.handle.recycle(p);
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            allocations.set(0);
        }

        @TearDown(Level.Iteration)
        public void tearDownIteration() {
            int allocs = allocations.get();
            if (allocs != 0) {
                throw new AssertionError("Allocations occurred during timed work: " + allocs);
            }
        }

        @TearDown(Level.Trial)
        public void tearDownTrial() {
            Probe q = recycler.get();
            if (q != p) {
                throw new AssertionError("Expected same instance");
            }
            q.handle.recycle(q);
        }
    }

    @Benchmark
    public void sameThreadGetRecycle(SameThreadState s, Blackhole bh) {
        Probe p = s.recycler.get();
        p.handle.recycle(p);
        bh.consume(p);
    }

    @State(Scope.Thread)
    public static class CrossThreadState {
        TestRecycler recycler;
        Probe p;
        AtomicInteger allocations;
        ArrayBlockingQueue<Probe> handoff;
        ArrayBlockingQueue<Boolean> ack;
        Thread companion;
        volatile boolean stop;
        Probe lastHandedOff;
        Probe lastReclaimed;

        @Setup(Level.Trial)
        public void setupTrial() {
            allocations = new AtomicInteger();
            recycler = new TestRecycler(1024, 1, 32, allocations);
            p = recycler.get();
            p.handle.recycle(p);
            p = recycler.get();
            handoff = new ArrayBlockingQueue<>(1);
            ack = new ArrayBlockingQueue<>(1);
            stop = false;
            companion = new Thread(() -> {
                while (!stop) {
                    try {
                        Probe probe = handoff.poll(10, TimeUnit.MILLISECONDS);
                        if (probe != null) {
                            probe.handle.recycle(probe);
                            ack.put(Boolean.TRUE);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            });
            companion.setDaemon(true);
            companion.start();
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            allocations.set(0);
            lastHandedOff = null;
            lastReclaimed = null;
        }

        @TearDown(Level.Iteration)
        public void tearDownIteration() {
            int allocs = allocations.get();
            if (allocs != 0) {
                throw new AssertionError("Allocations occurred during timed work: " + allocs);
            }
            if (lastHandedOff != lastReclaimed) {
                throw new AssertionError("Re-claimed a different instance");
            }
        }

        @TearDown(Level.Trial)
        public void tearDownTrial() throws Exception {
            stop = true;
            companion.interrupt();
            companion.join(1000);
            if (companion.isAlive()) {
                throw new AssertionError("Companion thread did not stop");
            }
            if (p != null) {
                p.handle.recycle(p);
                p = null;
            }
        }
    }

    @Benchmark
    public void crossThreadRecycleHandoff(CrossThreadState s, Blackhole bh) throws Exception {
        s.lastHandedOff = s.p;
        s.handoff.put(s.p);
        s.ack.take();
        Probe q = s.recycler.get();
        s.lastReclaimed = q;
        s.p = q;
        bh.consume(q);
    }

    @State(Scope.Thread)
    public static class BulkState {
        static final int BATCH = 64;
        TestRecycler recycler;
        AtomicInteger allocations;
        Probe[] firstBatch;
        Probe[] secondBatch;

        @Setup(Level.Trial)
        public void setupTrial() {
            allocations = new AtomicInteger();
            recycler = new TestRecycler(8, 1, 4, allocations);
            firstBatch = new Probe[BATCH];
            secondBatch = new Probe[BATCH];
        }

        @TearDown(Level.Iteration)
        public void tearDownIteration() {
            int reused = 0;
            for (int i = 0; i < BATCH; i++) {
                Probe q = secondBatch[i];
                if (q == null) {
                    throw new AssertionError("secondBatch[" + i + "] is null");
                }
                for (int j = 0; j < BATCH; j++) {
                    if (q == firstBatch[j]) {
                        reused++;
                        break;
                    }
                }
            }
            if (reused > 8) {
                throw new AssertionError("Reused more than capacity: " + reused);
            }

            IdentityHashMap<Probe, Boolean> seen = new IdentityHashMap<>();
            for (int i = 0; i < BATCH; i++) {
                Probe q = secondBatch[i];
                if (seen.put(q, Boolean.TRUE) != null) {
                    throw new AssertionError("Duplicate Probe in secondBatch at index " + i);
                }
            }
            seen.clear();
            for (int i = 0; i < BATCH; i++) {
                Probe p = firstBatch[i];
                if (p == null) {
                    throw new AssertionError("firstBatch[" + i + "] is null");
                }
                if (seen.put(p, Boolean.TRUE) != null) {
                    throw new AssertionError("Duplicate Probe in firstBatch at index " + i);
                }
            }
        }
    }

    @Benchmark
    @OperationsPerInvocation(64)
    public void bulkReleaseRespectsCapacity(BulkState s, Blackhole bh) {
        for (int i = 0; i < BulkState.BATCH; i++) {
            s.firstBatch[i] = s.recycler.get();
        }
        for (int i = 0; i < BulkState.BATCH; i++) {
            Probe p = s.firstBatch[i];
            p.handle.recycle(p);
        }
        for (int i = 0; i < BulkState.BATCH; i++) {
            s.secondBatch[i] = s.recycler.get();
        }
        for (int i = 0; i < BulkState.BATCH; i++) {
            Probe p = s.secondBatch[i];
            p.handle.recycle(p);
        }
        bh.consume(s.secondBatch);
    }

    @State(Scope.Thread)
    public static class DoubleRecycleState {
        TestRecycler recycler;
        AtomicInteger allocations;
        int expectedExceptions;
        int invocations;
        int unexpectedNoThrow;
        Probe lastP;
        Probe lastQ;

        @Setup(Level.Trial)
        public void setupTrial() {
            allocations = new AtomicInteger();
            recycler = new TestRecycler(1024, 1, 32, allocations);
            Probe initial = recycler.get();
            initial.handle.recycle(initial);
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            expectedExceptions = 0;
            invocations = 0;
            unexpectedNoThrow = 0;
            lastP = null;
            lastQ = null;
        }

        @TearDown(Level.Iteration)
        public void tearDownIteration() {
            if (invocations == 0) {
                throw new AssertionError("No invocations");
            }
            if (expectedExceptions != invocations) {
                throw new AssertionError("Expected exceptions: " + expectedExceptions + ", invocations: " + invocations);
            }
            if (unexpectedNoThrow != 0) {
                throw new AssertionError("Double recycle did not throw: " + unexpectedNoThrow);
            }
            if (lastP != lastQ) {
                throw new AssertionError("Re-claimed different instance");
            }
        }
    }

    @Benchmark
    public void doubleRecycleStillRejected(DoubleRecycleState s, Blackhole bh) {
        Probe p = s.recycler.get();
        s.lastP = p;
        p.handle.recycle(p);
        boolean threw = false;
        try {
            p.handle.recycle(p);
        } catch (IllegalStateException e) {
            threw = true;
            s.expectedExceptions++;
        }
        if (!threw) {
            s.unexpectedNoThrow++;
        }
        Probe q = s.recycler.get();
        s.lastQ = q;
        q.handle.recycle(q);
        s.invocations++;
        bh.consume(q);
    }
}

package io.netty.microbench.recipes;

import io.netty.util.Recycler;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class ScenarioBench {

    private static final int MAX_CAPACITY = 64;
    private static final int RATIO = 1;
    private static final int CHUNK_SIZE = 16;

    private static final int MAIN_OPS = 10000;
    private static final int SECONDARY_BATCHES = 500;
    private static final int SECONDARY_BATCH_SIZE = 16;
    private static final int REGRESSION_OPS = 10000;

    static final class Pooled {
        final Recycler.Handle<Pooled> handle;

        Pooled(Recycler.Handle<Pooled> handle) {
            this.handle = handle;
        }

        void recycle() {
            handle.recycle(this);
        }
    }

    static final class PooledRecycler extends Recycler<Pooled> {
        PooledRecycler(int maxCapacityPerThread, int ratio, int chunkSize) {
            super(maxCapacityPerThread, ratio, chunkSize);
        }

        @Override
        protected Pooled newObject(Recycler.Handle<Pooled> handle) {
            return new Pooled(handle);
        }
    }

    @State(Scope.Thread)
    public static class MainState {
        PooledRecycler recycler;

        @Setup(Level.Trial)
        public void setup() {
            recycler = new PooledRecycler(MAX_CAPACITY, RATIO, CHUNK_SIZE);
            Pooled p = recycler.get();
            p.recycle();
        }
    }

    @Benchmark
    @OperationsPerInvocation(MAIN_OPS)
    public Pooled mainScenario(MainState state) {
        PooledRecycler r = state.recycler;
        Pooled last = null;
        for (int i = 0; i < MAIN_OPS; i++) {
            last = r.get();
            last.recycle();
        }
        return last;
    }

    @State(Scope.Thread)
    public static class SecondaryState {
        PooledRecycler recycler;
        Pooled[] batch;

        @Setup(Level.Trial)
        public void setup() {
            recycler = new PooledRecycler(MAX_CAPACITY, RATIO, CHUNK_SIZE);
            batch = new Pooled[SECONDARY_BATCH_SIZE];
            for (int i = 0; i < SECONDARY_BATCH_SIZE; i++) {
                batch[i] = recycler.get();
            }
            for (int i = 0; i < SECONDARY_BATCH_SIZE; i++) {
                batch[i].recycle();
            }
        }
    }

    @Benchmark
    @OperationsPerInvocation(SECONDARY_BATCHES)
    public Pooled secondaryScenario(SecondaryState state) {
        PooledRecycler r = state.recycler;
        Pooled[] b = state.batch;
        Pooled last = null;
        for (int i = 0; i < SECONDARY_BATCHES; i++) {
            for (int j = 0; j < SECONDARY_BATCH_SIZE; j++) {
                b[j] = r.get();
            }
            last = b[SECONDARY_BATCH_SIZE - 1];
            for (int j = 0; j < SECONDARY_BATCH_SIZE; j++) {
                b[j].recycle();
            }
        }
        return last;
    }

    @State(Scope.Thread)
    public static class RegressionState {
        PooledRecycler recycler;

        @Setup(Level.Trial)
        public void setup() {
            recycler = new PooledRecycler(MAX_CAPACITY, RATIO, CHUNK_SIZE);
        }
    }

    @Benchmark
    @OperationsPerInvocation(REGRESSION_OPS)
    public Pooled regressionScenario(RegressionState state) {
        PooledRecycler r = state.recycler;
        Pooled last = null;
        for (int i = 0; i < REGRESSION_OPS; i++) {
            last = r.get();
        }
        return last;
    }
}

package io.netty.util.internal;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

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

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@State(Scope.Benchmark)
public class ScenarioBench {

    private static final int MAIN_LEN = 256;

    private static final int SEC_START1 = 3;
    private static final int SEC_START2 = 7;
    private static final int SEC_LEN = 37;
    private static final int SEC_A_CAP = 128;
    private static final int SEC_B_CAP = 128;

    private static final int REG_START1 = 5;
    private static final int REG_START2 = 9;
    private static final int REG_CAP = 32;
    private static final int REG_MAX_LEN = 7;
    private static final int REG_BATCH = 16;

    private byte[] mainA;
    private byte[] mainB;

    private byte[] secA;
    private byte[] secB;

    private byte[] regA;
    private byte[] regB;
    private byte[] regBMismatch;
    private int regExpectedMask;

    @Setup(Level.Trial)
    public void setup() {
        if (!PlatformDependent0.hasUnsafe()) {
            throw new AssertionError("PlatformDependent0.hasUnsafe() returned false; this workload requires the Unsafe-based equals implementation");
        }

        mainA = new byte[MAIN_LEN];
        mainB = new byte[MAIN_LEN];
        for (int i = 0; i < MAIN_LEN; i++) {
            byte v = (byte) (i * 31 + 7);
            mainA[i] = v;
            mainB[i] = v;
        }
        if (!sliceEquals(mainA, 0, mainB, 0, MAIN_LEN) || !Arrays.equals(mainA, mainB)) {
            throw new AssertionError("main inputs are not equal");
        }

        secA = new byte[SEC_A_CAP];
        secB = new byte[SEC_B_CAP];
        for (int k = 0; k < SEC_LEN; k++) {
            byte v = (byte) (k * 17 + 3);
            secA[SEC_START1 + k] = v;
            secB[SEC_START2 + k] = v;
        }
        if (!sliceEquals(secA, SEC_START1, secB, SEC_START2, SEC_LEN)) {
            throw new AssertionError("secondary slices are not equal");
        }
        if (!Arrays.equals(Arrays.copyOfRange(secA, SEC_START1, SEC_START1 + SEC_LEN),
                           Arrays.copyOfRange(secB, SEC_START2, SEC_START2 + SEC_LEN))) {
            throw new AssertionError("secondary slices are not equal (Arrays.copyOfRange)");
        }

        regA = new byte[REG_CAP];
        regB = new byte[REG_CAP];
        for (int k = 0; k <= REG_MAX_LEN; k++) {
            byte v = (byte) (k * 13 + 5);
            regA[REG_START1 + k] = v;
            regB[REG_START2 + k] = v;
        }
        regBMismatch = Arrays.copyOf(regB, REG_CAP);
        regBMismatch[REG_START2] = (byte) (regBMismatch[REG_START2] ^ 0x5A);

        int mask = 0;
        int bit = 0;
        for (int len = 0; len <= REG_MAX_LEN; len++) {
            if (sliceEquals(regA, REG_START1, regB, REG_START2, len)) {
                mask |= (1 << bit);
            }
            bit++;
            if (sliceEquals(regA, REG_START1, regBMismatch, REG_START2, len)) {
                mask |= (1 << bit);
            }
            bit++;
        }
        if (bit != REG_BATCH) {
            throw new AssertionError("regression batch width " + bit + " != " + REG_BATCH);
        }
        for (int len = 0; len <= REG_MAX_LEN; len++) {
            if (!sliceEquals(regA, REG_START1, regB, REG_START2, len)) {
                throw new AssertionError("regression equal slice diverges at length " + len);
            }
            boolean mismatchExpected = (len == 0);
            if (sliceEquals(regA, REG_START1, regBMismatch, REG_START2, len) != mismatchExpected) {
                throw new AssertionError("regression mismatch expectation wrong at length " + len);
            }
        }
        regExpectedMask = mask;
    }

    @TearDown(Level.Trial)
    public void tearDown() {
        if (!sliceEquals(mainA, 0, mainB, 0, MAIN_LEN)) {
            throw new AssertionError("main inputs mutated");
        }
        if (!sliceEquals(secA, SEC_START1, secB, SEC_START2, SEC_LEN)) {
            throw new AssertionError("secondary inputs mutated");
        }
        int mask = 0;
        int bit = 0;
        for (int len = 0; len <= REG_MAX_LEN; len++) {
            if (sliceEquals(regA, REG_START1, regB, REG_START2, len)) {
                mask |= (1 << bit);
            }
            bit++;
            if (sliceEquals(regA, REG_START1, regBMismatch, REG_START2, len)) {
                mask |= (1 << bit);
            }
            bit++;
        }
        if (mask != regExpectedMask) {
            throw new AssertionError("regression inputs mutated: mask " + mask + " expected " + regExpectedMask);
        }
    }

    @Benchmark
    public void mainEqualsAlignedFullScan(Blackhole bh) {
        boolean res = PlatformDependent0.equals(mainA, 0, mainB, 0, MAIN_LEN);
        if (!res) {
            throw new AssertionError("PlatformDependent0.equals returned false for equal aligned 256-byte inputs");
        }
        bh.consume(res);
    }

    @Benchmark
    public void secondaryEqualsOffsetRemainderTrue(Blackhole bh) {
        boolean res = PlatformDependent0.equals(secA, SEC_START1, secB, SEC_START2, SEC_LEN);
        if (!res) {
            throw new AssertionError("PlatformDependent0.equals returned false for equal 37-byte slices at offsets 3 and 7");
        }
        bh.consume(res);
    }

    @Benchmark
    @OperationsPerInvocation(REG_BATCH)
    public void regressionEqualsShortLengthsAndEarlyMismatch(Blackhole bh) {
        int mask = 0;
        int bit = 0;
        for (int len = 0; len <= REG_MAX_LEN; len++) {
            if (PlatformDependent0.equals(regA, REG_START1, regB, REG_START2, len)) {
                mask |= (1 << bit);
            }
            bit++;
            if (PlatformDependent0.equals(regA, REG_START1, regBMismatch, REG_START2, len)) {
                mask |= (1 << bit);
            }
            bit++;
        }
        if (mask != regExpectedMask) {
            throw new AssertionError("PlatformDependent0.equals short-length mask " + mask + " expected " + regExpectedMask);
        }
        bh.consume(mask);
    }

    private static boolean sliceEquals(byte[] a, int aOff, byte[] b, int bOff, int len) {
        if (len == 0) {
            return true;
        }
        for (int k = 0; k < len; k++) {
            if (a[aOff + k] != b[bOff + k]) {
                return false;
            }
        }
        return true;
    }
}

package io.netty.microbench.recipes;

import io.netty.handler.codec.http.QueryStringEncoder;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class ScenarioBench {

    @State(Scope.Thread)
    public static class MainState {
        public final String name = "k";
        public final String value = repeatToLength("aZ0-._*", 1024);

        @Setup(Level.Trial)
        public void verify() {
            String actual = encode("/", name, value, null);
            String expected = "/?k=" + value;
            check("encodeLongUnreservedUtf8Value", expected, actual);
            if (actual.indexOf('%') >= 0) {
                throw new AssertionError("encodeLongUnreservedUtf8Value unexpectedly escaped a character");
            }
        }
    }

    @State(Scope.Thread)
    public static class IsoState {
        public final String name = "q";
        public final String value = repeatToLength("abcXYZ019-._*", 1024);

        @Setup(Level.Trial)
        public void verify() {
            String actual = encode("/search", name, value, StandardCharsets.ISO_8859_1);
            String expected = "/search?q=" + value;
            check("encodeLongUnreservedIso88591Value", expected, actual);
            if (actual.indexOf('%') >= 0) {
                throw new AssertionError("encodeLongUnreservedIso88591Value unexpectedly escaped a character");
            }
        }
    }

    @State(Scope.Thread)
    public static class MixedState {
        public final String name = "p";
        public final String value = repeatExact("aZ0-._* /&=", 64);

        @Setup(Level.Trial)
        public void verify() {
            String actual = encode("/", name, value, null);
            String expected = "/?p=" + repeatExact("aZ0-._*%20%2F%26%3D", 64);
            check("encodeMixedUnreservedAndReservedUtf8Value", expected, actual);
            if (!actual.contains("%20%2F%26%3D")) {
                throw new AssertionError("encodeMixedUnreservedAndReservedUtf8Value did not escape reserved characters");
            }
        }
    }

    @State(Scope.Thread)
    public static class SurrogateState {
        public final String name = "v";
        public final String prefix = repeatExact("aZ0-._*", 64);
        public final String value = prefix + "\u00e9" + "\uD83D\uDE00" + prefix;

        @Setup(Level.Trial)
        public void verify() {
            String actual = encode("/", name, value, null);
            String expected = "/?v=" + prefix + "%C3%A9%F0%9F%98%80" + prefix;
            check("encodeSurrogateAndNonAsciiUtf8Value", expected, actual);
            if (!actual.contains("%C3%A9%F0%9F%98%80")) {
                throw new AssertionError("encodeSurrogateAndNonAsciiUtf8Value did not encode non-ASCII characters as expected");
            }
        }
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public String encodeLongUnreservedUtf8Value(MainState state) {
        QueryStringEncoder encoder = new QueryStringEncoder("/");
        encoder.addParam(state.name, state.value);
        return encoder.toString();
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public String encodeLongUnreservedIso88591Value(IsoState state) {
        QueryStringEncoder encoder = new QueryStringEncoder("/search", StandardCharsets.ISO_8859_1);
        encoder.addParam(state.name, state.value);
        return encoder.toString();
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public String encodeMixedUnreservedAndReservedUtf8Value(MixedState state) {
        QueryStringEncoder encoder = new QueryStringEncoder("/");
        encoder.addParam(state.name, state.value);
        return encoder.toString();
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public String encodeSurrogateAndNonAsciiUtf8Value(SurrogateState state) {
        QueryStringEncoder encoder = new QueryStringEncoder("/");
        encoder.addParam(state.name, state.value);
        return encoder.toString();
    }

    private static String encode(String path, String name, String value, Charset charset) {
        QueryStringEncoder encoder = charset == null
                ? new QueryStringEncoder(path)
                : new QueryStringEncoder(path, charset);
        encoder.addParam(name, value);
        return encoder.toString();
    }

    private static void check(String label, String expected, String actual) {
        if (!expected.equals(actual)) {
            int i = 0;
            int n = Math.min(expected.length(), actual.length());
            while (i < n && expected.charAt(i) == actual.charAt(i)) {
                i++;
            }
            throw new AssertionError(label + " mismatch at index " + i
                    + " expectedLength=" + expected.length()
                    + " actualLength=" + actual.length());
        }
    }

    private static String repeatExact(String pattern, int times) {
        StringBuilder sb = new StringBuilder(pattern.length() * times);
        for (int i = 0; i < times; i++) {
            sb.append(pattern);
        }
        return sb.toString();
    }

    private static String repeatToLength(String pattern, int length) {
        StringBuilder sb = new StringBuilder(length);
        while (sb.length() < length) {
            int remaining = length - sb.length();
            if (remaining >= pattern.length()) {
                sb.append(pattern);
            } else {
                sb.append(pattern, 0, remaining);
            }
        }
        return sb.toString();
    }
}

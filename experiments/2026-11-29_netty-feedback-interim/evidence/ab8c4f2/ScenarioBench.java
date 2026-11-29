package io.netty.handler.codec.http2;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.util.AsciiString;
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

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class ScenarioBench {

    private static final Http2HeadersEncoder.SensitivityDetector NEVER_SENSITIVE =
            (name, value) -> false;

    @State(Scope.Thread)
    public static class MainState {
        HpackEncoder encoder;
        Http2Headers headers;
        ByteBuf out;

        @Setup(Level.Trial)
        public void setup() throws Http2Exception {
            out = Unpooled.buffer(64);
            encoder = new HpackEncoder();
            encoder.setMaxHeaderTableSize(out, 0);
            out.clear();
            headers = new DefaultHttp2Headers();
            headers.add(AsciiString.cached(":method"), AsciiString.cached("PUT"));
        }

        @TearDown(Level.Trial)
        public void tearDown() {
            out.release();
        }
    }

    @State(Scope.Thread)
    public static class SecondaryState {
        HpackEncoder encoder;
        Http2Headers headers;
        ByteBuf out;

        @Setup(Level.Trial)
        public void setup() throws Http2Exception {
            out = Unpooled.buffer(64);
            encoder = new HpackEncoder();
            encoder.setMaxHeaderTableSize(out, 0);
            out.clear();
            headers = new DefaultHttp2Headers();
            headers.add(AsciiString.cached(":status"), AsciiString.cached("500"));
        }

        @TearDown(Level.Trial)
        public void tearDown() {
            out.release();
        }
    }

    @State(Scope.Thread)
    public static class RegressionState {
        HpackEncoder encoder;
        Http2Headers headers;
        ByteBuf out;

        @Setup(Level.Trial)
        public void setup() {
            out = Unpooled.buffer(64);
            encoder = new HpackEncoder();
            headers = new DefaultHttp2Headers();
            headers.add(AsciiString.cached(":method"), AsciiString.cached("GET"));
        }

        @TearDown(Level.Trial)
        public void tearDown() {
            out.release();
        }
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public int encodeStaticEarlyNameMismatch(MainState state) throws Http2Exception {
        state.out.clear();
        state.encoder.encodeHeaders(1, state.out, state.headers, NEVER_SENSITIVE);
        return state.out.readableBytes();
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public int encodeStaticRepeatedNameTailMatch(SecondaryState state) throws Http2Exception {
        state.out.clear();
        state.encoder.encodeHeaders(1, state.out, state.headers, NEVER_SENSITIVE);
        return state.out.readableBytes();
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public int encodeDynamicExactStaticMatchNoTableMutation(RegressionState state) throws Http2Exception {
        state.out.clear();
        state.encoder.encodeHeaders(1, state.out, state.headers, NEVER_SENSITIVE);
        return state.out.readableBytes();
    }

    public static void main(String[] args) throws Exception {
        validate();
        org.openjdk.jmh.Main.main(args);
    }

    static void validate() throws Exception {
        validateMain();
        validateSecondary();
        validateRegression();
    }

    private static void validateMain() throws Exception {
        ByteBuf out = Unpooled.buffer(64);
        try {
            HpackEncoder encoder = new HpackEncoder();
            encoder.setMaxHeaderTableSize(out, 0);
            out.clear();
            Http2Headers headers = new DefaultHttp2Headers();
            headers.add(AsciiString.cached(":method"), AsciiString.cached("PUT"));
            encoder.encodeHeaders(1, out, headers, NEVER_SENSITIVE);
            assertEquals(5, out.readableBytes(), "main readableBytes");
            assertEquals(0x02, out.getByte(0) & 0xFF, "main byte0");
            assertEquals(0x03, out.getByte(1) & 0xFF, "main byte1");
            assertEquals(0x50, out.getByte(2) & 0xFF, "main byte2");
            assertEquals(0x55, out.getByte(3) & 0xFF, "main byte3");
            assertEquals(0x54, out.getByte(4) & 0xFF, "main byte4");
            assertEquals(0, encoder.length(), "main length");
            assertEquals(0L, encoder.size(), "main size");
            out.clear();
            encoder.encodeHeaders(1, out, headers, NEVER_SENSITIVE);
            assertEquals(5, out.readableBytes(), "main second readableBytes");
            assertEquals(0x02, out.getByte(0) & 0xFF, "main second byte0");
            assertEquals(0, encoder.length(), "main second length");
            assertEquals(0L, encoder.size(), "main second size");
        } finally {
            out.release();
        }
    }

    private static void validateSecondary() throws Exception {
        ByteBuf out = Unpooled.buffer(64);
        try {
            HpackEncoder encoder = new HpackEncoder();
            encoder.setMaxHeaderTableSize(out, 0);
            out.clear();
            Http2Headers headers = new DefaultHttp2Headers();
            headers.add(AsciiString.cached(":status"), AsciiString.cached("500"));
            encoder.encodeHeaders(1, out, headers, NEVER_SENSITIVE);
            assertEquals(1, out.readableBytes(), "secondary readableBytes");
            assertEquals(0x8E, out.getByte(0) & 0xFF, "secondary byte0");
            assertEquals(0, encoder.length(), "secondary length");
            assertEquals(0L, encoder.size(), "secondary size");
        } finally {
            out.release();
        }

        ByteBuf out2 = Unpooled.buffer(64);
        try {
            HpackEncoder encoder2 = new HpackEncoder();
            encoder2.setMaxHeaderTableSize(out2, 0);
            out2.clear();
            Http2Headers headers2 = new DefaultHttp2Headers();
            headers2.add(AsciiString.cached(":status"), AsciiString.cached("599"));
            encoder2.encodeHeaders(1, out2, headers2, NEVER_SENSITIVE);
            assertEquals(5, out2.readableBytes(), "secondary boundary readableBytes");
            assertEquals(0x08, out2.getByte(0) & 0xFF, "secondary boundary byte0");
            assertEquals(0x03, out2.getByte(1) & 0xFF, "secondary boundary byte1");
            assertEquals(0x35, out2.getByte(2) & 0xFF, "secondary boundary byte2");
            assertEquals(0x39, out2.getByte(3) & 0xFF, "secondary boundary byte3");
            assertEquals(0x39, out2.getByte(4) & 0xFF, "secondary boundary byte4");
        } finally {
            out2.release();
        }
    }

    private static void validateRegression() throws Exception {
        ByteBuf out = Unpooled.buffer(64);
        try {
            HpackEncoder encoder = new HpackEncoder();
            Http2Headers headers = new DefaultHttp2Headers();
            headers.add(AsciiString.cached(":method"), AsciiString.cached("GET"));
            encoder.encodeHeaders(1, out, headers, NEVER_SENSITIVE);
            assertEquals(1, out.readableBytes(), "regression readableBytes");
            assertEquals(0x82, out.getByte(0) & 0xFF, "regression byte0");
            assertEquals(0, encoder.length(), "regression length");
            assertEquals(0L, encoder.size(), "regression size");
            out.clear();
            encoder.encodeHeaders(1, out, headers, NEVER_SENSITIVE);
            assertEquals(1, out.readableBytes(), "regression second readableBytes");
            assertEquals(0x82, out.getByte(0) & 0xFF, "regression second byte0");
            assertEquals(0, encoder.length(), "regression second length");
            assertEquals(0L, encoder.size(), "regression second size");
        } finally {
            out.release();
        }

        ByteBuf out2 = Unpooled.buffer(64);
        try {
            HpackEncoder encoder2 = new HpackEncoder();
            Http2Headers headers2 = new DefaultHttp2Headers();
            headers2.add(AsciiString.cached(":method"), AsciiString.cached("PUT"));
            encoder2.encodeHeaders(1, out2, headers2, NEVER_SENSITIVE);
            assertEquals(5, out2.readableBytes(), "regression negative readableBytes");
            assertEquals(0x42, out2.getByte(0) & 0xFF, "regression negative byte0");
            assertEquals(0x03, out2.getByte(1) & 0xFF, "regression negative byte1");
            assertEquals(0x50, out2.getByte(2) & 0xFF, "regression negative byte2");
            assertEquals(0x55, out2.getByte(3) & 0xFF, "regression negative byte3");
            assertEquals(0x54, out2.getByte(4) & 0xFF, "regression negative byte4");
            assertEquals(1, encoder2.length(), "regression negative length");
            if (encoder2.size() <= 0) {
                throw new AssertionError("regression negative size: expected > 0 but was " + encoder2.size());
            }
        } finally {
            out2.release();
        }
    }

    private static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + ": expected " + expected + " but was " + actual);
        }
    }

    private static void assertEquals(long expected, long actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + ": expected " + expected + " but was " + actual);
        }
    }
}

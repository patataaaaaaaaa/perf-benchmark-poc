package io.netty.buffer;

import io.netty.util.CharsetUtil;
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

import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * Standalone JMH suite for {@code ByteBuf.toString(Charset)} workloads, which are served by
 * {@code ByteBufUtil.decodeString(...)} for {@link AbstractByteBuf} based buffers.
 *
 * <p>All buffer state is per-thread ({@link Scope#Thread}); buffers are created once in
 * {@link Setup @Setup(Level.Trial)} and released in {@link TearDown @TearDown(Level.Trial)}.
 * Every benchmark performs exactly one logical decode of a fixed, immutable payload, hence the
 * constant {@link OperationsPerInvocation} of 1. Buffers are never mutated on the timed path, so
 * there is no state drift, and no helper threads are created.</p>
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class ScenarioBench {

    private static final Charset UTF8 = CharsetUtil.UTF_8;

    /** "A" + e-acute + CJK ideograph + U+1D11E + '-': 1 + 2 + 3 + 4 + 1 = 11 UTF-8 bytes. */
    private static final String UNIT = "A\u00e9\u4e2d\ud834\udd1e-";

    private static final int MAIN_BYTES = 8 * 1024;

    private static final int SEC_PREFIX = 37;
    private static final int SEC_UNITS = 1116; // 1116 * 11 = 12276
    private static final int SEC_TAIL = 12;    // + 12 ASCII bytes = 12288 = 12 KiB
    private static final int SEC_BYTES = 12 * 1024;

    private static final int COMP_UNITS = 558; // 558 * 11 = 6138
    private static final int COMP_TAIL = 6;    // + 6 ASCII bytes = 6144 = 6 KiB
    private static final int COMP_BYTES = 6 * 1024;
    private static final int COMP_C0 = 1024;
    private static final int COMP_C1 = 3072;

    private static final int MAL_BYTES = 64;

    private ByteBuf mainBuf;
    private String mainExpected;

    private ByteBuf secondaryBuf;
    private String secondaryExpected;

    private CompositeByteBuf compositeBuf;
    private String compositeExpected;

    private ByteBuf malformedBuf;
    private String malformedExpected;

    @Setup(Level.Trial)
    public void setUp() {
        setUpMain();
        setUpSecondary();
        setUpComposite();
        setUpMalformed();
    }

    @TearDown(Level.Trial)
    public void tearDown() {
        if (mainBuf != null) {
            mainBuf.release();
            mainBuf = null;
        }
        if (secondaryBuf != null) {
            secondaryBuf.release();
            secondaryBuf = null;
        }
        if (compositeBuf != null) {
            // The composite owns its components (addComponents with ownership), so releasing it
            // releases the three wrapped heap buffers exactly once.
            compositeBuf.release();
            compositeBuf = null;
        }
        if (malformedBuf != null) {
            malformedBuf.release();
            malformedBuf = null;
        }
    }

    /** Contiguous heap buffer, pure ASCII, readerIndex == 0: reported slow path. */
    @Benchmark
    @OperationsPerInvocation(1)
    public String mainUtf8AsciiHeapToString(Blackhole bh) {
        String decoded = mainBuf.toString(UTF8);
        bh.consume(decoded);
        return decoded;
    }

    /** Direct (non-array) buffer with a nonzero readerIndex and mixed 1/2/3/4-byte UTF-8 text. */
    @Benchmark
    @OperationsPerInvocation(1)
    public String secondaryUtf8NonAsciiDirectToStringWithOffset(Blackhole bh) {
        String decoded = secondaryBuf.toString(UTF8);
        bh.consume(decoded);
        return decoded;
    }

    /** Multi-component buffer (nioBufferCount() > 1): temporary copy path inside decodeString. */
    @Benchmark
    @OperationsPerInvocation(1)
    public String regressionCompositeUtf8ToString(Blackhole bh) {
        String decoded = compositeBuf.toString(UTF8);
        bh.consume(decoded);
        return decoded;
    }

    /** Malformed UTF-8: replacement-character semantics must be preserved by any rewrite. */
    @Benchmark
    @OperationsPerInvocation(1)
    public String regressionMalformedUtf8ToString(Blackhole bh) {
        String decoded = malformedBuf.toString(UTF8);
        bh.consume(decoded);
        return decoded;
    }

    private void setUpMain() {
        final String pattern = "abcdefghijklmnopqrstuvwxyz0123456789";
        byte[] bytes = new byte[MAIN_BYTES];
        StringBuilder text = new StringBuilder(MAIN_BYTES);
        for (int i = 0; i < MAIN_BYTES; i++) {
            char c = pattern.charAt(i % pattern.length());
            text.append(c);
            bytes[i] = (byte) c;
        }
        mainExpected = text.toString();

        mainBuf = Unpooled.buffer(MAIN_BYTES);
        mainBuf.writeBytes(bytes);

        check(mainBuf.readerIndex() == 0, "main readerIndex");
        check(mainBuf.readableBytes() == MAIN_BYTES, "main readableBytes");
        check(mainBuf.hasArray(), "main hasArray");
        check(mainBuf.nioBufferCount() == 1, "main nioBufferCount");
        check(mainExpected.length() == MAIN_BYTES, "main expected length");
        check(mainExpected.equals(mainBuf.toString(UTF8)), "main decode");
    }

    private void setUpSecondary() {
        StringBuilder text = new StringBuilder(SEC_UNITS * UNIT.length() + SEC_TAIL);
        for (int i = 0; i < SEC_UNITS; i++) {
            text.append(UNIT);
        }
        for (int i = 0; i < SEC_TAIL; i++) {
            text.append('x');
        }
        secondaryExpected = text.toString();

        byte[] body = secondaryExpected.getBytes(UTF8);
        check(body.length == SEC_BYTES, "secondary body length " + body.length);

        byte[] prefix = new byte[SEC_PREFIX];
        Arrays.fill(prefix, (byte) 'p');

        secondaryBuf = Unpooled.directBuffer(SEC_PREFIX + SEC_BYTES);
        secondaryBuf.writeBytes(prefix);
        secondaryBuf.writeBytes(body);
        secondaryBuf.readerIndex(SEC_PREFIX);

        check(secondaryBuf.readableBytes() == SEC_BYTES, "secondary readableBytes");
        check(!secondaryBuf.hasArray(), "secondary !hasArray");
        check(secondaryBuf.nioBufferCount() == 1, "secondary nioBufferCount");

        String decoded = secondaryBuf.toString(UTF8);
        check(secondaryExpected.equals(decoded), "secondary decode");
        check(stableHash(secondaryExpected) == stableHash(decoded), "secondary hash");
    }

    private void setUpComposite() {
        StringBuilder text = new StringBuilder(COMP_UNITS * UNIT.length() + COMP_TAIL);
        for (int i = 0; i < COMP_UNITS; i++) {
            text.append(UNIT);
        }
        for (int i = 0; i < COMP_TAIL; i++) {
            text.append('x');
        }
        compositeExpected = text.toString();

        byte[] all = compositeExpected.getBytes(UTF8);
        check(all.length == COMP_BYTES, "composite body length " + all.length);

        // Full components (writerIndex == capacity) so the composite cannot merge them away and
        // nioBufferCount() stays > 1. Component boundaries deliberately fall inside multi-byte
        // sequences (1024 % 11 == 1, 4096 % 11 == 4).
        ByteBuf c0 = Unpooled.wrappedBuffer(Arrays.copyOfRange(all, 0, COMP_C0));
        ByteBuf c1 = Unpooled.wrappedBuffer(Arrays.copyOfRange(all, COMP_C0, COMP_C0 + COMP_C1));
        ByteBuf c2 = Unpooled.wrappedBuffer(Arrays.copyOfRange(all, COMP_C0 + COMP_C1, COMP_BYTES));

        CompositeByteBuf composite = Unpooled.compositeBuffer(3);
        composite.addComponents(true, c0, c1, c2);
        compositeBuf = composite;

        check(compositeBuf.readableBytes() == COMP_BYTES, "composite readableBytes");
        check(compositeBuf.nioBufferCount() > 1, "composite nioBufferCount " + compositeBuf.nioBufferCount());

        String decoded = compositeBuf.toString(UTF8);
        check(compositeExpected.equals(decoded), "composite decode");
        check(decoded.indexOf('\uFFFD') < 0, "composite has no replacement chars");
    }

    private void setUpMalformed() {
        byte[] bytes = new byte[MAL_BYTES];
        int p = 0;
        p = putAscii(bytes, p, "hello-");
        p = put(bytes, p, 0xC3, 0xA9);          // valid 2-byte sequence
        p = putAscii(bytes, p, "-x-");
        p = put(bytes, p, 0xC3);                // lead byte followed by ASCII '-'
        p = putAscii(bytes, p, "-");
        p = putAscii(bytes, p, "Z");
        p = put(bytes, p, 0xE4, 0xB8);          // truncated 3-byte sequence
        p = putAscii(bytes, p, "Z");
        p = put(bytes, p, 0x80);                // lone continuation byte
        p = put(bytes, p, 0xF0, 0x9D, 0x84);    // truncated 4-byte sequence
        p = putAscii(bytes, p, "A");
        while (p < MAL_BYTES) {
            bytes[p++] = (byte) 'q';
        }
        check(p == MAL_BYTES, "malformed length");

        // Reference decoding of the very same bytes with the JDK UTF-8 decoder
        // (default REPLACE action, the same action CharsetUtil.decoder uses).
        malformedExpected = new String(bytes, UTF8);
        check(malformedExpected.indexOf('\uFFFD') >= 0, "malformed expected has replacement chars");
        check(countReplacements(malformedExpected) >= 4, "malformed replacement count");

        malformedBuf = Unpooled.buffer(MAL_BYTES);
        malformedBuf.writeBytes(bytes);

        check(malformedBuf.readableBytes() == MAL_BYTES, "malformed readableBytes");
        check(malformedExpected.equals(malformedBuf.toString(UTF8)), "malformed decode");
    }

    private static int put(byte[] dst, int pos, int... values) {
        for (int value : values) {
            dst[pos++] = (byte) value;
        }
        return pos;
    }

    private static int putAscii(byte[] dst, int pos, String ascii) {
        for (int i = 0; i < ascii.length(); i++) {
            dst[pos++] = (byte) ascii.charAt(i);
        }
        return pos;
    }

    private static int countReplacements(String s) {
        int count = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '\uFFFD') {
                count++;
            }
        }
        return count;
    }

    private static int stableHash(String s) {
        int hash = 17;
        for (int i = 0; i < s.length(); i++) {
            hash = 31 * hash + s.charAt(i);
        }
        return hash;
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("validation failed: " + message);
        }
    }
}

package io.netty.handler.codec.http2;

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

@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class ScenarioBench {

    private static final int STATIC_TABLE_LENGTH = 61;
    private static final int UNKNOWN_COUNT = 64;

    private AsciiString[] staticNames;
    private AsciiString[] staticValues;
    private int[] expectedFirstIndex;
    private AsciiString[] unknownNames;

    private long expectedMainChecksum;
    private long expectedSecondaryChecksum;
    private long expectedRegressionChecksum;

    @Setup(Level.Trial)
    public void setUp() {
        staticNames = new AsciiString[STATIC_TABLE_LENGTH];
        staticValues = new AsciiString[STATIC_TABLE_LENGTH];
        expectedFirstIndex = new int[STATIC_TABLE_LENGTH];

        initStaticTable();
        initUnknownNames();

        expectedMainChecksum = checksum(expectedFirstIndex);
        expectedSecondaryChecksum = checksumRange(1, STATIC_TABLE_LENGTH);
        expectedRegressionChecksum = checksumMisses(UNKNOWN_COUNT);
    }

    private void initStaticTable() {
        set(1, ":authority", "", 1);
        set(2, ":method", "GET", 2);
        set(3, ":method", "POST", 2);
        set(4, ":path", "/", 4);
        set(5, ":path", "/index.html", 4);
        set(6, ":scheme", "http", 6);
        set(7, ":scheme", "https", 6);
        set(8, ":status", "200", 8);
        set(9, ":status", "204", 8);
        set(10, ":status", "206", 8);
        set(11, ":status", "304", 8);
        set(12, ":status", "400", 8);
        set(13, ":status", "404", 8);
        set(14, ":status", "500", 8);
        set(15, "accept-charset", "", 15);
        set(16, "accept-encoding", "gzip, deflate", 16);
        set(17, "accept-language", "", 17);
        set(18, "accept-ranges", "", 18);
        set(19, "accept", "", 19);
        set(20, "access-control-allow-origin", "", 20);
        set(21, "age", "", 21);
        set(22, "allow", "", 22);
        set(23, "authorization", "", 23);
        set(24, "cache-control", "", 24);
        set(25, "content-disposition", "", 25);
        set(26, "content-encoding", "", 26);
        set(27, "content-language", "", 27);
        set(28, "content-length", "", 28);
        set(29, "content-location", "", 29);
        set(30, "content-range", "", 30);
        set(31, "content-type", "", 31);
        set(32, "cookie", "", 32);
        set(33, "date", "", 33);
        set(34, "etag", "", 34);
        set(35, "expect", "", 35);
        set(36, "expires", "", 36);
        set(37, "from", "", 37);
        set(38, "host", "", 38);
        set(39, "if-match", "", 39);
        set(40, "if-modified-since", "", 40);
        set(41, "if-none-match", "", 41);
        set(42, "if-range", "", 42);
        set(43, "if-unmodified-since", "", 43);
        set(44, "last-modified", "", 44);
        set(45, "link", "", 45);
        set(46, "location", "", 46);
        set(47, "max-forwards", "", 47);
        set(48, "proxy-authenticate", "", 48);
        set(49, "proxy-authorization", "", 49);
        set(50, "range", "", 50);
        set(51, "referer", "", 51);
        set(52, "refresh", "", 52);
        set(53, "retry-after", "", 53);
        set(54, "server", "", 54);
        set(55, "set-cookie", "", 55);
        set(56, "strict-transport-security", "", 56);
        set(57, "transfer-encoding", "", 57);
        set(58, "user-agent", "", 58);
        set(59, "vary", "", 59);
        set(60, "via", "", 60);
        set(61, "www-authenticate", "", 61);
    }

    private void set(int index, String name, String value, int firstIndex) {
        int i = index - 1;
        staticNames[i] = AsciiString.cached(name);
        staticValues[i] = value.isEmpty() ? AsciiString.EMPTY_STRING : AsciiString.cached(value);
        expectedFirstIndex[i] = firstIndex;
    }

    private void initUnknownNames() {
        unknownNames = new AsciiString[UNKNOWN_COUNT];
        unknownNames[0] = AsciiString.cached("accept-encoding2");
        for (int i = 1; i < UNKNOWN_COUNT; i++) {
            unknownNames[i] = AsciiString.cached("x-netty-bench-" + (i - 1));
        }
    }

    @Benchmark
    @OperationsPerInvocation(STATIC_TABLE_LENGTH)
    public long benchmarkStaticNameIndexLookup() {
        long checksum = 0;
        AsciiString[] names = staticNames;
        for (int i = 0; i < names.length; i++) {
            checksum = checksum * 31 + HpackStaticTable.getIndex(names[i]);
        }
        return checksum;
    }

    @Benchmark
    @OperationsPerInvocation(STATIC_TABLE_LENGTH)
    public long benchmarkStaticNameValueIndexLookup() {
        long checksum = 0;
        AsciiString[] names = staticNames;
        AsciiString[] values = staticValues;
        for (int i = 0; i < names.length; i++) {
            checksum = checksum * 31 + HpackStaticTable.getIndexInsensitive(names[i], values[i]);
        }
        return checksum;
    }

    @Benchmark
    @OperationsPerInvocation(UNKNOWN_COUNT)
    public long benchmarkUnknownStaticNameMissLookup() {
        long checksum = 0;
        AsciiString[] names = unknownNames;
        for (int i = 0; i < names.length; i++) {
            checksum = checksum * 31 + HpackStaticTable.getIndex(names[i]);
        }
        return checksum;
    }

    @TearDown(Level.Iteration)
    public void validate() {
        validateMain();
        validateSecondary();
        validateRegression();
    }

    private void validateMain() {
        long checksum = 0;
        for (int i = 0; i < staticNames.length; i++) {
            int index = HpackStaticTable.getIndex(staticNames[i]);
            if (index != expectedFirstIndex[i] || index < 1 || index > STATIC_TABLE_LENGTH) {
                throw new AssertionError("unexpected first index for " + staticNames[i] + ": " + index);
            }
            checksum = checksum * 31 + index;
        }
        if (checksum != expectedMainChecksum) {
            throw new AssertionError("unexpected main checksum: " + checksum);
        }
    }

    private void validateSecondary() {
        long checksum = 0;
        for (int i = 0; i < staticNames.length; i++) {
            int expected = i + 1;
            int index = HpackStaticTable.getIndexInsensitive(staticNames[i], staticValues[i]);
            if (index != expected) {
                throw new AssertionError("unexpected exact index for " + staticNames[i] + ": " + index);
            }
            checksum = checksum * 31 + index;
        }
        if (checksum != expectedSecondaryChecksum) {
            throw new AssertionError("unexpected secondary checksum: " + checksum);
        }
    }

    private void validateRegression() {
        long checksum = 0;
        for (int i = 0; i < unknownNames.length; i++) {
            int index = HpackStaticTable.getIndex(unknownNames[i]);
            if (index != HpackStaticTable.NOT_FOUND) {
                throw new AssertionError("expected miss for " + unknownNames[i] + " but got " + index);
            }
            checksum = checksum * 31 + index;
        }
        if (checksum != expectedRegressionChecksum) {
            throw new AssertionError("unexpected miss checksum: " + checksum);
        }
    }

    private static long checksum(int[] values) {
        long checksum = 0;
        for (int i = 0; i < values.length; i++) {
            checksum = checksum * 31 + values[i];
        }
        return checksum;
    }

    private static long checksumRange(int start, int end) {
        long checksum = 0;
        for (int i = start; i <= end; i++) {
            checksum = checksum * 31 + i;
        }
        return checksum;
    }

    private static long checksumMisses(int count) {
        long checksum = 0;
        for (int i = 0; i < count; i++) {
            checksum = checksum * 31 + HpackStaticTable.NOT_FOUND;
        }
        return checksum;
    }
}

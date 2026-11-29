package io.netty.handler.codec;

import io.netty.util.AsciiString;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@OperationsPerInvocation(ScenarioBench.OPS_PER_INVOCATION)
public class ScenarioBench {

    public static final int OPS_PER_INVOCATION = 1;

    private static final String DEC_DATE = "Sun, 27 Dec 2016 19:37:15 GMT";
    private static final String FEB_WRAPPED = "xxSat, 27 fEb 2016 01:02:03 GMTyy";
    private static final String FEB_TEXT = "Sat, 27 fEb 2016 01:02:03 GMT";
    private static final String INVALID_DATE = "Sun, 27 Xxx 2016 19:37:15 GMT";

    private long expectedDecMillis;
    private long expectedFebMillis;
    private AsciiString febSlice;

    @Setup
    public void setUp() {
        expectedDecMillis = utcMillis(2016, Calendar.DECEMBER, 27, 19, 37, 15);
        expectedFebMillis = utcMillis(2016, Calendar.FEBRUARY, 27, 1, 2, 3);

        AsciiString backing = new AsciiString(FEB_WRAPPED);
        int start = 2;
        febSlice = backing.subSequence(start, start + FEB_TEXT.length(), false);

        verify(DateFormatter.parseHttpDate(DEC_DATE), expectedDecMillis, "Dec");
        verify(DateFormatter.parseHttpDate(febSlice, 0, febSlice.length()), expectedFebMillis, "Feb");
        if (DateFormatter.parseHttpDate(INVALID_DATE) != null) {
            throw new AssertionError("invalid month was accepted");
        }
    }

    private static long utcMillis(int year, int month, int day, int hour, int minute, int second) {
        GregorianCalendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.MONTH, month);
        cal.set(Calendar.DAY_OF_MONTH, day);
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, second);
        return cal.getTimeInMillis();
    }

    private static void verify(Date date, long expectedMillis, String label) {
        if (date == null || date.getTime() != expectedMillis) {
            throw new AssertionError(label + " parse mismatch: " + date);
        }
    }

    @Benchmark
    public long parseHttpDateDecember() {
        Date date = DateFormatter.parseHttpDate(DEC_DATE);
        return date == null ? Long.MIN_VALUE : date.getTime();
    }

    @Benchmark
    public long parseHttpDateAsciiFebruaryRange() {
        Date date = DateFormatter.parseHttpDate(febSlice, 0, febSlice.length());
        return date == null ? Long.MIN_VALUE : date.getTime();
    }

    @Benchmark
    public boolean parseHttpDateInvalidMonthRejected() {
        return DateFormatter.parseHttpDate(INVALID_DATE) == null;
    }
}

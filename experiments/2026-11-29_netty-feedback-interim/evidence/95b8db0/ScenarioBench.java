package io.netty.handler.codec.http;

import io.netty.util.CharsetUtil;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class ScenarioBench {

    private static final int MAIN_KEY_COUNT = 16;
    private static final int MAIN_MAX_PARAMS = 32;
    private static final int LONG_ESCAPE_RUNS = 32;
    private static final int NO_ESCAPE_LENGTH = 1024;
    private static final String PATTERN = "abcdefghijklmnopqrstuvwxyz0123456789";

    private String formBody;
    private String expectedMainCanonical;
    private String pathUri;
    private String expectedPath;
    private String expectedRawPath;
    private String noEscapeInput;

    @Setup
    public void setup() {
        buildMainInput();
        buildSecondaryInput();
        buildRegressionInput();
    }

    private void buildMainInput() {
        StringBuilder body = new StringBuilder(1024);
        StringBuilder expected = new StringBuilder(1024);
        for (int i = 0; i < MAIN_KEY_COUNT; i++) {
            if (i > 0) {
                body.append('&');
            }
            String key = "k" + i;
            body.append(key).append('=');
            String rawValue;
            String decodedValue;
            if (i == 0) {
                StringBuilder raw = new StringBuilder();
                StringBuilder dec = new StringBuilder();
                raw.append("lead+");
                dec.append("lead ");
                for (int j = 0; j < LONG_ESCAPE_RUNS; j++) {
                    raw.append("%E2%82%AC");
                    dec.append('\u20AC');
                }
                raw.append("+%20tail");
                dec.append("  tail");
                rawValue = raw.toString();
                decodedValue = dec.toString();
            } else {
                rawValue = "v" + i + "%2Bplus+and%20space";
                decodedValue = "v" + i + "+plus and space";
            }
            body.append(rawValue);
            expected.append(key).append('=').append(decodedValue).append('|');
        }
        formBody = body.toString();
        expectedMainCanonical = expected.toString();

        QueryStringDecoder decoder = new QueryStringDecoder(formBody, CharsetUtil.UTF_8, false, MAIN_MAX_PARAMS);
        Map<String, List<String>> params = decoder.parameters();
        if (params.size() != MAIN_KEY_COUNT) {
            throw new IllegalStateException("Unexpected parameter count: " + params.size());
        }
        StringBuilder actual = new StringBuilder(1024);
        for (Map.Entry<String, List<String>> entry : params.entrySet()) {
            actual.append(entry.getKey()).append('=');
            List<String> values = entry.getValue();
            for (int i = 0; i < values.size(); i++) {
                if (i > 0) {
                    actual.append(',');
                }
                actual.append(values.get(i));
            }
            actual.append('|');
        }
        if (!expectedMainCanonical.equals(actual.toString())) {
            throw new IllegalStateException("Form decoding mismatch. expected=" + expectedMainCanonical + " actual=" + actual);
        }
    }

    private void buildSecondaryInput() {
        pathUri = "/a%20b/%E2%82%AC+c%2Bd?x=1";
        expectedPath = "/a b/\u20AC+c+d";
        expectedRawPath = "/a%20b/%E2%82%AC+c%2Bd";
        QueryStringDecoder decoder = new QueryStringDecoder(pathUri, CharsetUtil.UTF_8);
        String actualPath = decoder.path();
        if (!expectedPath.equals(actualPath)) {
            throw new IllegalStateException("Path mismatch. expected=" + expectedPath + " actual=" + actualPath);
        }
        String actualRawPath = decoder.rawPath();
        if (!expectedRawPath.equals(actualRawPath)) {
            throw new IllegalStateException("Raw path mismatch. expected=" + expectedRawPath + " actual=" + actualRawPath);
        }
    }

    private void buildRegressionInput() {
        StringBuilder sb = new StringBuilder(NO_ESCAPE_LENGTH);
        while (sb.length() < NO_ESCAPE_LENGTH) {
            sb.append(PATTERN);
        }
        sb.setLength(NO_ESCAPE_LENGTH);
        noEscapeInput = sb.toString();
        if (noEscapeInput.length() != NO_ESCAPE_LENGTH) {
            throw new IllegalStateException("Unexpected input length");
        }
        if (noEscapeInput.indexOf('%') >= 0 || noEscapeInput.indexOf('+') >= 0) {
            throw new IllegalStateException("Regression input unexpectedly contains escape characters");
        }
        String decoded = QueryStringDecoder.decodeComponent(noEscapeInput, CharsetUtil.UTF_8);
        if (!noEscapeInput.equals(decoded)) {
            throw new IllegalStateException("Fast path altered the input");
        }
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public Map<String, List<String>> decodeEscapedFormParameters() {
        QueryStringDecoder decoder = new QueryStringDecoder(formBody, CharsetUtil.UTF_8, false, MAIN_MAX_PARAMS);
        return decoder.parameters();
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public String decodeEscapedPathPreservingPlus() {
        QueryStringDecoder decoder = new QueryStringDecoder(pathUri, CharsetUtil.UTF_8);
        return decoder.path();
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public String decodeComponentNoEscapeFastPath() {
        return QueryStringDecoder.decodeComponent(noEscapeInput, CharsetUtil.UTF_8);
    }
}

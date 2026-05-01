package br.edu.benchmark;

import java.util.Locale;

public record BenchmarkResult(
        String algorithm,
        String mode,
        InputType inputType,
        int size,
        int threads,
        int sample,
        long elapsedNanos,
        boolean sorted
) {
    public String toCsv() {
        double millis = elapsedNanos / 1_000_000.0;
        return String.format(
                Locale.US,
                "%s,%s,%s,%d,%d,%d,%d,%.6f,%s",
                algorithm,
                mode,
                inputType.csvName(),
                size,
                threads,
                sample,
                elapsedNanos,
                millis,
                sorted
        );
    }
}

package br.edu.benchmark;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class SummaryWriter {
    private SummaryWriter() {
    }

    public static void write(Path path, List<BenchmarkResult> results) throws IOException {
        Map<Key, Stats> stats = new HashMap<>();
        for (BenchmarkResult result : results) {
            Key key = new Key(
                    result.algorithm(),
                    result.mode(),
                    result.inputType(),
                    result.size(),
                    result.threads()
            );
            stats.computeIfAbsent(key, ignored -> new Stats()).add(result.elapsedNanos() / 1_000_000.0);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("algoritmo,modo,tipo_entrada,tamanho,threads,amostras,media_ms,min_ms,max_ms,desvio_padrao_ms");
            writer.newLine();

            stats.entrySet().stream()
                    .sorted(Comparator.comparing((Map.Entry<Key, Stats> entry) -> entry.getKey().algorithm)
                            .thenComparing(entry -> entry.getKey().inputType)
                            .thenComparingInt(entry -> entry.getKey().size)
                            .thenComparingInt(entry -> entry.getKey().threads))
                    .forEach(entry -> writeLine(writer, entry.getKey(), entry.getValue()));
        }
    }

    private static void writeLine(BufferedWriter writer, Key key, Stats stats) {
        try {
            writer.write(String.format(
                    Locale.US,
                    "%s,%s,%s,%d,%d,%d,%.6f,%.6f,%.6f,%.6f",
                    key.algorithm,
                    key.mode,
                    key.inputType.csvName(),
                    key.size,
                    key.threads,
                    stats.count,
                    stats.mean(),
                    stats.min,
                    stats.max,
                    stats.standardDeviation()
            ));
            writer.newLine();
        } catch (IOException exception) {
            throw new IllegalStateException("Erro ao escrever resumo", exception);
        }
    }

    private record Key(String algorithm, String mode, InputType inputType, int size, int threads) {
    }

    private static class Stats {
        private int count;
        private double sum;
        private double sumSquares;
        private double min = Double.POSITIVE_INFINITY;
        private double max = Double.NEGATIVE_INFINITY;

        void add(double value) {
            count++;
            sum += value;
            sumSquares += value * value;
            min = Math.min(min, value);
            max = Math.max(max, value);
        }

        double mean() {
            return sum / count;
        }

        double standardDeviation() {
            if (count < 2) {
                return 0.0;
            }
            double variance = (sumSquares - (sum * sum / count)) / (count - 1);
            return Math.sqrt(Math.max(variance, 0.0));
        }
    }
}

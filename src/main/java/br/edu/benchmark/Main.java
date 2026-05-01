package br.edu.benchmark;

import java.io.BufferedWriter;
import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Main {
    private static final int SAMPLES = 5;
    private static final int[] SIZES = {1_000, 5_000, 10_000};
    private static final int[] THREADS = {1, 2, 4};
    private static final DateTimeFormatter FILE_DATE = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    public static void main(String[] args) throws IOException {
        List<SortAlgorithm> algorithms = List.of(
                new QuickSort(),
                new MergeSort(),
                new CountingSort(),
                new InsertionSort()
        );

        Files.createDirectories(Path.of("results"));
        Path csv = Path.of("results", "resultados-completos-" + LocalDateTime.now().format(FILE_DATE) + ".csv");
        try (BufferedWriter writer = Files.newBufferedWriter(csv, StandardCharsets.UTF_8)) {
            writer.write("algoritmo,modo,tipo_entrada,tamanho,threads,amostra,tempo_ns,tempo_ms,ordenado,media_ms,min_ms,max_ms,desvio_padrao_ms");
            writer.newLine();

            printHeader(csv);

            for (SortAlgorithm algorithm : algorithms) {
                printAlgorithmHeader(algorithm.name());

                for (InputType inputType : InputType.values()) {
                    printInputHeader(inputType);

                    for (int size : SIZES) {
                        int[] base = DataSetFactory.create(size, inputType, 42L + size + inputType.ordinal());

                        for (int threads : THREADS) {
                            List<BenchmarkResult> samples = new ArrayList<>();
                            boolean sorted = true;

                            for (int sample = 1; sample <= SAMPLES; sample++) {
                                int[] values = DataSetFactory.copyOf(base);
                                long started = System.nanoTime();
                                algorithm.sort(values, threads);
                                long elapsed = System.nanoTime() - started;
                                sorted = sorted && DataSetFactory.isSorted(values);

                                BenchmarkResult result = new BenchmarkResult(
                                        algorithm.name(),
                                        threads == 1 ? "serial" : "paralelo",
                                        inputType,
                                        size,
                                        threads,
                                        sample,
                                        elapsed,
                                        sorted
                                );

                                samples.add(result);
                            }

                            Stats stats = Stats.from(samples);
                            for (BenchmarkResult sample : samples) {
                                writer.write(toCompleteCsv(sample, stats));
                                writer.newLine();
                            }

                            printResultLine(size, threads, stats, sorted);
                        }
                    }
                }

                System.out.println();
            }
        }

        System.out.println("CSV unico gerado em:");
        System.out.println(csv.toAbsolutePath());
        openCsv(csv);
    }

    private static void printHeader(Path csv) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println(" ANALISE DE 4 ALGORITMOS DE ORDENACAO - SERIAL E PARALELO");
        System.out.println("============================================================");
        System.out.println("Algoritmos: Quick Sort, Merge Sort, Counting Sort, Insertion Sort");
        System.out.println("Amostras por teste: " + SAMPLES);
        System.out.println("Tamanhos: 1000, 5000, 10000");
        System.out.println("Threads: 1, 2, 4");
        System.out.println("CSV unico: " + csv.toAbsolutePath());
        System.out.println();
    }

    private static void printAlgorithmHeader(String algorithm) {
        System.out.println("------------------------------------------------------------");
        System.out.println(algorithm.toUpperCase(Locale.ROOT));
        System.out.println("------------------------------------------------------------");
    }

    private static void printInputHeader(InputType inputType) {
        System.out.println();
        System.out.println("Entrada: " + inputType.csvName());
        System.out.println("+---------+---------+--------------+--------------+--------------+---------+");
        System.out.println("| Tamanho | Threads | Media (ms)   | Min (ms)     | Max (ms)     | OK      |");
        System.out.println("+---------+---------+--------------+--------------+--------------+---------+");
    }

    private static void printResultLine(int size, int threads, Stats stats, boolean sorted) {
        System.out.printf(
                Locale.US,
                "| %7d | %7d | %12.4f | %12.4f | %12.4f | %-7s |%n",
                size,
                threads,
                stats.mean(),
                stats.min(),
                stats.max(),
                sorted ? "true" : "false"
        );
    }

    private static String toCompleteCsv(BenchmarkResult result, Stats stats) {
        return String.format(
                Locale.US,
                "%s,%s,%s,%d,%d,%d,%d,%.6f,%s,%.6f,%.6f,%.6f,%.6f",
                result.algorithm(),
                result.mode(),
                result.inputType().csvName(),
                result.size(),
                result.threads(),
                result.sample(),
                result.elapsedNanos(),
                result.elapsedNanos() / 1_000_000.0,
                result.sorted(),
                stats.mean(),
                stats.min(),
                stats.max(),
                stats.standardDeviation()
        );
    }

    private static void openCsv(Path csv) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Ambiente sem interface grafica. Abra o CSV pelo caminho acima.");
            return;
        }

        try {
            if (!Desktop.isDesktopSupported()) {
                System.out.println("Nao foi possivel abrir automaticamente: Desktop API indisponivel.");
                return;
            }
            Desktop.getDesktop().open(csv.toFile());
            System.out.println("CSV aberto automaticamente.");
        } catch (IOException | UnsupportedOperationException | SecurityException | Error exception) {
            System.out.println("Nao foi possivel abrir automaticamente o CSV.");
            System.out.println("Abra manualmente o arquivo acima.");
        }
    }

    private record Stats(double mean, double min, double max, double standardDeviation) {
        static Stats from(List<BenchmarkResult> samples) {
            double sum = 0.0;
            double sumSquares = 0.0;
            double min = Double.POSITIVE_INFINITY;
            double max = Double.NEGATIVE_INFINITY;

            for (BenchmarkResult sample : samples) {
                double millis = sample.elapsedNanos() / 1_000_000.0;
                sum += millis;
                sumSquares += millis * millis;
                min = Math.min(min, millis);
                max = Math.max(max, millis);
            }

            double mean = sum / samples.size();
            double variance = samples.size() < 2
                    ? 0.0
                    : (sumSquares - (sum * sum / samples.size())) / (samples.size() - 1);
            return new Stats(mean, min, max, Math.sqrt(Math.max(variance, 0.0)));
        }
    }
}

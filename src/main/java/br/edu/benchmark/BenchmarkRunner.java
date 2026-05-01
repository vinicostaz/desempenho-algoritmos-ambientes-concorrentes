package br.edu.benchmark;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BenchmarkRunner {
    private static final int SAMPLES = 5;
    private static final int[] DEFAULT_SIZES = {1_000, 5_000, 10_000, 25_000};
    private static final DateTimeFormatter FILE_DATE = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    public static void main(String[] args) throws IOException {
        Config config = Config.parse(args);
        List<SortAlgorithm> algorithms = List.of(
                new QuickSort(),
                new MergeSort(),
                new CountingSort(),
                new InsertionSort()
        );

        Files.createDirectories(config.outputDir());
        Path csv = config.outputDir().resolve("benchmark-" + LocalDateTime.now().format(FILE_DATE) + ".csv");
        List<BenchmarkResult> results = new ArrayList<>();

        try (BufferedWriter writer = Files.newBufferedWriter(csv, StandardCharsets.UTF_8)) {
            writer.write("algoritmo,modo,tipo_entrada,tamanho,threads,amostra,tempo_ns,tempo_ms,ordenado");
            writer.newLine();

            for (InputType inputType : InputType.values()) {
                for (int size : config.sizes()) {
                    int[] base = DataSetFactory.create(size, inputType, config.seed() + size + inputType.ordinal());
                    for (SortAlgorithm algorithm : algorithms) {
                        runSamples(writer, results, algorithm, base, inputType, size, 1);
                        for (int threads : config.threadCounts()) {
                            if (threads > 1) {
                                runSamples(writer, results, algorithm, base, inputType, size, threads);
                            }
                        }
                    }
                }
            }
        }

        Path summary = config.outputDir().resolve("resumo-" + LocalDateTime.now().format(FILE_DATE) + ".csv");
        SummaryWriter.write(summary, results);
        System.out.println("CSV detalhado gerado em: " + csv.toAbsolutePath());
        System.out.println("CSV resumido gerado em: " + summary.toAbsolutePath());
    }

    private static void runSamples(
            BufferedWriter writer,
            List<BenchmarkResult> results,
            SortAlgorithm algorithm,
            int[] base,
            InputType inputType,
            int size,
            int threads
    ) throws IOException {
        String mode = threads <= 1 ? "serial" : "paralelo";
        for (int sample = 1; sample <= SAMPLES; sample++) {
            int[] values = DataSetFactory.copyOf(base);
            long started = System.nanoTime();
            algorithm.sort(values, threads);
            long elapsed = System.nanoTime() - started;
            boolean sorted = DataSetFactory.isSorted(values);

            BenchmarkResult result = new BenchmarkResult(
                    algorithm.name(), mode, inputType, size, threads, sample, elapsed, sorted
            );
            results.add(result);
            writer.write(result.toCsv());
            writer.newLine();

            if (!sorted) {
                throw new IllegalStateException("Falha de ordenacao em " + algorithm.name());
            }
        }
    }

    private record Config(Path outputDir, int[] sizes, int[] threadCounts, long seed) {
        static Config parse(String[] args) {
            Path outputDir = Path.of("results");
            int[] sizes = DEFAULT_SIZES;
            int maxThreads = Math.max(2, Runtime.getRuntime().availableProcessors());
            int[] threads = buildThreadCounts(maxThreads);
            long seed = 42L;

            for (String arg : args) {
                if (arg.startsWith("--out=")) {
                    outputDir = Path.of(arg.substring("--out=".length()));
                } else if (arg.startsWith("--sizes=")) {
                    sizes = parseInts(arg.substring("--sizes=".length()));
                } else if (arg.startsWith("--threads=")) {
                    threads = parseInts(arg.substring("--threads=".length()));
                } else if (arg.startsWith("--seed=")) {
                    seed = Long.parseLong(arg.substring("--seed=".length()));
                }
            }

            Arrays.sort(sizes);
            Arrays.sort(threads);
            return new Config(outputDir, sizes, threads, seed);
        }

        private static int[] parseInts(String csv) {
            return Arrays.stream(csv.split(","))
                    .map(String::trim)
                    .filter(value -> !value.isBlank())
                    .mapToInt(Integer::parseInt)
                    .filter(value -> value > 0)
                    .distinct()
                    .toArray();
        }

        private static int[] buildThreadCounts(int maxThreads) {
            List<Integer> values = new ArrayList<>();
            values.add(1);
            for (int threads = 2; threads <= maxThreads; threads *= 2) {
                values.add(threads);
            }
            if (!values.contains(maxThreads)) {
                values.add(maxThreads);
            }
            return values.stream().mapToInt(Integer::intValue).toArray();
        }
    }
}

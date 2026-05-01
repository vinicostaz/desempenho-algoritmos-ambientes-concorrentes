package br.edu.benchmark;

import java.util.ArrayList;
import java.util.List;

public class CountingSort implements SortAlgorithm {
    @Override
    public String name() {
        return "Counting Sort";
    }

    @Override
    public void sort(int[] values, int threads) {
        if (values.length < 2) {
            return;
        }

        int max = max(values);
        if (threads <= 1 || values.length < 8_192) {
            sequential(values, max);
            return;
        }

        parallel(values, max, Math.min(threads, values.length));
    }

    private static int max(int[] values) {
        int max = values[0];
        for (int value : values) {
            if (value > max) {
                max = value;
            }
        }
        return max;
    }

    private static void sequential(int[] values, int max) {
        int[] counts = new int[max + 1];
        for (int value : values) {
            counts[value]++;
        }
        writeSorted(values, counts);
    }

    private static void parallel(int[] values, int max, int workers) {
        int[][] localCounts = new int[workers][max + 1];
        int chunk = (values.length + workers - 1) / workers;
        List<Thread> threads = new ArrayList<>();

        for (int worker = 0; worker < workers; worker++) {
            int workerIndex = worker;
            int from = worker * chunk;
            int to = Math.min(values.length, from + chunk);
            Thread thread = new Thread(() -> {
                for (int i = from; i < to; i++) {
                    localCounts[workerIndex][values[i]]++;
                }
            });
            threads.add(thread);
            thread.start();
        }

        joinAll(threads);

        int[] counts = new int[max + 1];
        for (int value = 0; value < counts.length; value++) {
            int total = 0;
            for (int worker = 0; worker < workers; worker++) {
                total += localCounts[worker][value];
            }
            counts[value] = total;
        }

        writeSorted(values, counts);
    }

    private static void writeSorted(int[] values, int[] counts) {
        int index = 0;
        for (int value = 0; value < counts.length; value++) {
            int count = counts[value];
            for (int i = 0; i < count; i++) {
                values[index++] = value;
            }
        }
    }

    private static void joinAll(List<Thread> threads) {
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Execucao paralela interrompida", exception);
            }
        }
    }
}

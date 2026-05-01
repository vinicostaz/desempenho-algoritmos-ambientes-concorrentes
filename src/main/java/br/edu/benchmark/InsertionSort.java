package br.edu.benchmark;

import java.util.ArrayList;
import java.util.List;

public class InsertionSort implements SortAlgorithm {
    @Override
    public String name() {
        return "Insertion Sort";
    }

    @Override
    public void sort(int[] values, int threads) {
        if (threads <= 1 || values.length < 2_048) {
            sortRange(values, 0, values.length);
            return;
        }

        int workers = Math.min(threads, values.length);
        int chunk = (values.length + workers - 1) / workers;
        List<Thread> running = new ArrayList<>();

        for (int start = 0; start < values.length; start += chunk) {
            int from = start;
            int to = Math.min(values.length, start + chunk);
            Thread thread = new Thread(() -> sortRange(values, from, to));
            running.add(thread);
            thread.start();
        }

        joinAll(running);

        for (int width = chunk; width < values.length; width *= 2) {
            for (int left = 0; left < values.length; left += width * 2) {
                int mid = Math.min(values.length, left + width);
                int right = Math.min(values.length, left + width * 2);
                merge(values, left, mid, right);
            }
        }
    }

    static void sortRange(int[] values, int from, int to) {
        for (int i = from + 1; i < to; i++) {
            int current = values[i];
            int j = i - 1;
            while (j >= from && values[j] > current) {
                values[j + 1] = values[j];
                j--;
            }
            values[j + 1] = current;
        }
    }

    static void merge(int[] values, int left, int mid, int right) {
        if (left >= mid || mid >= right || values[mid - 1] <= values[mid]) {
            return;
        }

        int[] buffer = new int[right - left];
        int i = left;
        int j = mid;
        int k = 0;

        while (i < mid && j < right) {
            buffer[k++] = values[i] <= values[j] ? values[i++] : values[j++];
        }
        while (i < mid) {
            buffer[k++] = values[i++];
        }
        while (j < right) {
            buffer[k++] = values[j++];
        }
        System.arraycopy(buffer, 0, values, left, buffer.length);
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

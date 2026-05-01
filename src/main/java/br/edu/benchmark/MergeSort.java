package br.edu.benchmark;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

public class MergeSort implements SortAlgorithm {
    private static final int THRESHOLD = 8_192;

    @Override
    public String name() {
        return "Merge Sort";
    }

    @Override
    public void sort(int[] values, int threads) {
        int[] buffer = new int[values.length];
        if (threads <= 1 || values.length < THRESHOLD) {
            sequential(values, buffer, 0, values.length);
            return;
        }

        ForkJoinPool pool = new ForkJoinPool(threads);
        try {
            pool.invoke(new MergeTask(values, buffer, 0, values.length));
        } finally {
            pool.shutdown();
        }
    }

    private static void sequential(int[] values, int[] buffer, int left, int right) {
        if (right - left <= THRESHOLD) {
            InsertionSort.sortRange(values, left, right);
            return;
        }

        int mid = left + (right - left) / 2;
        sequential(values, buffer, left, mid);
        sequential(values, buffer, mid, right);
        merge(values, buffer, left, mid, right);
    }

    private static void merge(int[] values, int[] buffer, int left, int mid, int right) {
        if (values[mid - 1] <= values[mid]) {
            return;
        }

        int i = left;
        int j = mid;
        int k = left;

        while (i < mid && j < right) {
            buffer[k++] = values[i] <= values[j] ? values[i++] : values[j++];
        }
        while (i < mid) {
            buffer[k++] = values[i++];
        }
        while (j < right) {
            buffer[k++] = values[j++];
        }
        System.arraycopy(buffer, left, values, left, right - left);
    }

    private static class MergeTask extends RecursiveAction {
        private final int[] values;
        private final int[] buffer;
        private final int left;
        private final int right;

        MergeTask(int[] values, int[] buffer, int left, int right) {
            this.values = values;
            this.buffer = buffer;
            this.left = left;
            this.right = right;
        }

        @Override
        protected void compute() {
            if (right - left <= THRESHOLD) {
                InsertionSort.sortRange(values, left, right);
                return;
            }

            int mid = left + (right - left) / 2;
            invokeAll(new MergeTask(values, buffer, left, mid), new MergeTask(values, buffer, mid, right));
            merge(values, buffer, left, mid, right);
        }
    }
}

package br.edu.benchmark;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

public class QuickSort implements SortAlgorithm {
    private static final int THRESHOLD = 4_096;

    @Override
    public String name() {
        return "Quick Sort";
    }

    @Override
    public void sort(int[] values, int threads) {
        if (threads <= 1 || values.length < THRESHOLD) {
            quickSort(values, 0, values.length - 1);
            return;
        }

        ForkJoinPool pool = new ForkJoinPool(threads);
        try {
            pool.invoke(new QuickTask(values, 0, values.length - 1));
        } finally {
            pool.shutdown();
        }
    }

    private static void quickSort(int[] values, int low, int high) {
        while (low < high) {
            if (high - low <= THRESHOLD) {
                InsertionSort.sortRange(values, low, high + 1);
                return;
            }

            int pivot = partition(values, low, high);
            if (pivot - low < high - pivot) {
                quickSort(values, low, pivot);
                low = pivot + 1;
            } else {
                quickSort(values, pivot + 1, high);
                high = pivot;
            }
        }
    }

    private static int partition(int[] values, int low, int high) {
        int mid = low + (high - low) / 2;
        int pivot = median(values[low], values[mid], values[high]);
        int i = low;
        int j = high;

        while (true) {
            while (values[i] < pivot) {
                i++;
            }
            while (values[j] > pivot) {
                j--;
            }
            if (i >= j) {
                return j;
            }
            swap(values, i++, j--);
        }
    }

    private static int median(int a, int b, int c) {
        if ((a <= b && b <= c) || (c <= b && b <= a)) {
            return b;
        }
        if ((b <= a && a <= c) || (c <= a && a <= b)) {
            return a;
        }
        return c;
    }

    private static void swap(int[] values, int i, int j) {
        int temp = values[i];
        values[i] = values[j];
        values[j] = temp;
    }

    private static class QuickTask extends RecursiveAction {
        private final int[] values;
        private final int low;
        private final int high;

        QuickTask(int[] values, int low, int high) {
            this.values = values;
            this.low = low;
            this.high = high;
        }

        @Override
        protected void compute() {
            if (low >= high) {
                return;
            }
            if (high - low <= THRESHOLD) {
                InsertionSort.sortRange(values, low, high + 1);
                return;
            }

            int pivot = partition(values, low, high);
            invokeAll(new QuickTask(values, low, pivot), new QuickTask(values, pivot + 1, high));
        }
    }
}

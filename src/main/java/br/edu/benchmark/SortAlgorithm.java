package br.edu.benchmark;

public interface SortAlgorithm {
    String name();

    void sort(int[] values, int threads);
}

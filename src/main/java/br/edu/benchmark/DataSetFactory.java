package br.edu.benchmark;

import java.util.Arrays;
import java.util.Random;

public final class DataSetFactory {
    private DataSetFactory() {
    }

    public static int[] create(int size, InputType type, long seed) {
        Random random = new Random(seed);
        int[] values = new int[size];
        int maxValue = Math.max(100, size * 2);

        switch (type) {
            case RANDOM -> {
                for (int i = 0; i < size; i++) {
                    values[i] = random.nextInt(maxValue);
                }
            }
            case SORTED -> {
                for (int i = 0; i < size; i++) {
                    values[i] = i;
                }
            }
            case REVERSED -> {
                for (int i = 0; i < size; i++) {
                    values[i] = size - i;
                }
            }
            case FEW_UNIQUE -> {
                int uniqueValues = Math.max(2, Math.min(64, size / 16));
                for (int i = 0; i < size; i++) {
                    values[i] = random.nextInt(uniqueValues);
                }
            }
            default -> throw new IllegalArgumentException("Tipo de entrada nao suportado: " + type);
        }

        return values;
    }

    public static boolean isSorted(int[] values) {
        for (int i = 1; i < values.length; i++) {
            if (values[i - 1] > values[i]) {
                return false;
            }
        }
        return true;
    }

    public static int[] copyOf(int[] values) {
        return Arrays.copyOf(values, values.length);
    }
}

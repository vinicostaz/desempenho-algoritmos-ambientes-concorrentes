package br.edu.benchmark;

public enum InputType {
    RANDOM("aleatorio"),
    SORTED("ordenado"),
    REVERSED("reverso"),
    FEW_UNIQUE("poucos_unicos");

    private final String csvName;

    InputType(String csvName) {
        this.csvName = csvName;
    }

    public String csvName() {
        return csvName;
    }
}

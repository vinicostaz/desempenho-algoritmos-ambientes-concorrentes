package br.edu.benchmark;

import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ChartViewer {
    public static void main(String[] args) throws IOException {
        Path csv = args.length > 0 ? Path.of(args[0]) : latestSummary(Path.of("results"));
        List<Row> rows = load(csv);
        SwingUtilities.invokeLater(() -> show(rows, csv));
    }

    private static Path latestSummary(Path dir) throws IOException {
        try (var files = Files.list(dir)) {
            return files
                    .filter(path -> path.getFileName().toString().startsWith("resumo-"))
                    .filter(path -> path.getFileName().toString().endsWith(".csv"))
                    .max(Comparator.comparingLong(path -> path.toFile().lastModified()))
                    .orElseThrow(() -> new IOException("Nenhum arquivo resumo-*.csv encontrado em " + dir));
        }
    }

    private static List<Row> load(Path csv) throws IOException {
        List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
        List<Row> rows = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(",");
            rows.add(new Row(
                    parts[0],
                    parts[1],
                    parts[2],
                    Integer.parseInt(parts[3]),
                    Integer.parseInt(parts[4]),
                    Double.parseDouble(parts[6])
            ));
        }
        return rows;
    }

    private static void show(List<Row> rows, Path csv) {
        JFrame frame = new JFrame("Analise de Algoritmos de Ordenacao");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JComboBox<String> algorithm = new JComboBox<>(distinct(rows, Field.ALGORITHM));
        JComboBox<String> inputType = new JComboBox<>(distinct(rows, Field.INPUT_TYPE));
        JComboBox<String> threads = new JComboBox<>(distinct(rows, Field.THREADS));
        ChartPanel chart = new ChartPanel(rows);

        JPanel controls = new JPanel();
        controls.add(new JLabel("Algoritmo"));
        controls.add(algorithm);
        controls.add(new JLabel("Entrada"));
        controls.add(inputType);
        controls.add(new JLabel("Threads"));
        controls.add(threads);

        Runnable update = () -> chart.setFilter(
                (String) algorithm.getSelectedItem(),
                (String) inputType.getSelectedItem(),
                Integer.parseInt((String) threads.getSelectedItem())
        );
        algorithm.addActionListener(event -> update.run());
        inputType.addActionListener(event -> update.run());
        threads.addActionListener(event -> update.run());
        update.run();

        frame.add(controls, BorderLayout.NORTH);
        frame.add(chart, BorderLayout.CENTER);
        frame.add(new JLabel("Arquivo: " + csv.toAbsolutePath()), BorderLayout.SOUTH);
        frame.setSize(960, 620);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static String[] distinct(List<Row> rows, Field field) {
        Set<String> values = new LinkedHashSet<>();
        rows.stream()
                .sorted(Comparator.comparing(Row::algorithm)
                        .thenComparing(Row::inputType)
                        .thenComparingInt(Row::threads))
                .forEach(row -> values.add(switch (field) {
                    case ALGORITHM -> row.algorithm();
                    case INPUT_TYPE -> row.inputType();
                    case THREADS -> Integer.toString(row.threads());
                }));
        return values.toArray(String[]::new);
    }

    private enum Field {
        ALGORITHM,
        INPUT_TYPE,
        THREADS
    }

    private record Row(String algorithm, String mode, String inputType, int size, int threads, double meanMs) {
    }

    private static class ChartPanel extends JPanel {
        private final List<Row> rows;
        private String algorithm;
        private String inputType;
        private int threads;

        ChartPanel(List<Row> rows) {
            this.rows = rows;
            setPreferredSize(new Dimension(900, 520));
            setBackground(Color.WHITE);
        }

        void setFilter(String algorithm, String inputType, int threads) {
            this.algorithm = algorithm;
            this.inputType = inputType;
            this.threads = threads;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            List<Row> filtered = rows.stream()
                    .filter(row -> row.algorithm().equals(algorithm))
                    .filter(row -> row.inputType().equals(inputType))
                    .filter(row -> row.threads() == threads)
                    .sorted(Comparator.comparingInt(Row::size))
                    .toList();

            int left = 78;
            int top = 38;
            int right = getWidth() - 32;
            int bottom = getHeight() - 64;
            g.setColor(new Color(245, 247, 250));
            g.fillRect(left, top, right - left, bottom - top);
            g.setColor(new Color(42, 48, 56));
            g.drawLine(left, bottom, right, bottom);
            g.drawLine(left, top, left, bottom);

            g.drawString("Tempo medio (ms)", 12, top - 14);
            g.drawString("Tamanho da entrada", (left + right) / 2 - 52, getHeight() - 22);

            if (filtered.isEmpty()) {
                g.drawString("Sem dados para o filtro selecionado.", left + 24, top + 32);
                return;
            }

            double maxTime = filtered.stream().mapToDouble(Row::meanMs).max().orElse(1.0);
            int minSize = filtered.stream().mapToInt(Row::size).min().orElse(0);
            int maxSize = filtered.stream().mapToInt(Row::size).max().orElse(1);
            drawGrid(g, left, top, right, bottom, maxTime);
            drawLine(g, filtered, left, top, right, bottom, minSize, maxSize, maxTime);
        }

        private void drawGrid(Graphics2D g, int left, int top, int right, int bottom, double maxTime) {
            FontMetrics metrics = g.getFontMetrics();
            g.setColor(new Color(215, 221, 229));
            for (int i = 0; i <= 5; i++) {
                int y = bottom - (int) ((bottom - top) * (i / 5.0));
                g.drawLine(left, y, right, y);
                String label = String.format("%.1f", maxTime * i / 5.0);
                g.setColor(new Color(67, 76, 88));
                g.drawString(label, left - metrics.stringWidth(label) - 8, y + 4);
                g.setColor(new Color(215, 221, 229));
            }
        }

        private void drawLine(
                Graphics2D g,
                List<Row> filtered,
                int left,
                int top,
                int right,
                int bottom,
                int minSize,
                int maxSize,
                double maxTime
        ) {
            int previousX = -1;
            int previousY = -1;
            int width = right - left;
            int height = bottom - top;

            g.setColor(new Color(33, 116, 185));
            for (Row row : filtered) {
                double sizeRatio = maxSize == minSize ? 0.5 : (row.size() - minSize) / (double) (maxSize - minSize);
                int x = left + (int) (width * sizeRatio);
                int y = bottom - (int) (height * (row.meanMs() / maxTime));

                if (previousX >= 0) {
                    g.drawLine(previousX, previousY, x, y);
                }
                g.fillOval(x - 5, y - 5, 10, 10);
                g.drawString(Integer.toString(row.size()), x - 16, bottom + 20);
                g.drawString(String.format("%.2f", row.meanMs()), x - 18, y - 10);
                previousX = x;
                previousY = y;
            }
        }
    }
}

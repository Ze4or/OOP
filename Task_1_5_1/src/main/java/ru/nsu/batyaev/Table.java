package ru.nsu.batyaev;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class Table extends Element {

    public enum Alignment {
        LEFT, CENTER, RIGHT
    }

    public static final Alignment ALIGN_LEFT = Alignment.LEFT;
    public static final Alignment ALIGN_CENTER = Alignment.CENTER;
    public static final Alignment ALIGN_RIGHT = Alignment.RIGHT;

    private final List<Row> rows;
    private final List<Alignment> alignments;

    public Table(List<Row> rows, List<Alignment> alignments) {
        this.rows = List.copyOf(rows);
        this.alignments = List.copyOf(alignments);
    }

    @Override
    public String serialize() {
        if (rows.isEmpty()) {
            return "";
        }

        int colCount = rows.stream()
                .mapToInt(r -> r.cells.size())
                .max()
                .orElse(0);
        if (colCount == 0) {
            return "";
        }

        String[][] matrix = new String[rows.size()][colCount];
        int[] colWidths = new int[colCount];
        Arrays.fill(colWidths, 3);

        for (int r = 0; r < rows.size(); r++) {
            List<Element> cells = rows.get(r).cells;
            for (int c = 0; c < colCount; c++) {
                String value = c < cells.size() ? cells.get(c).serialize() : "";
                matrix[r][c] = value;
                colWidths[c] = Math.max(colWidths[c], value.length());
            }
        }

        StringBuilder sb = new StringBuilder();

        // Заголовок таблицы
        sb.append(formatRow(matrix[0], colWidths));

        // Строка разделителей с выравниванием
        sb.append("\n|");
        for (int c = 0; c < colCount; c++) {
            sb.append(formatSeparator(colWidths[c], getAlignment(c))).append("|");
        }

        // Остальные строки
        for (int r = 1; r < rows.size(); r++) {
            sb.append("\n").append(formatRow(matrix[r], colWidths));
        }

        return sb.toString();
    }

    private Alignment getAlignment(int colIndex) {
        return colIndex < alignments.size() ? alignments.get(colIndex) : ALIGN_LEFT;
    }

    private String formatRow(String[] row, int[] colWidths) {
        StringBuilder sb = new StringBuilder("|");
        for (int c = 0; c < row.length; c++) {
            sb.append(" ")
                    .append(pad(row[c], colWidths[c], getAlignment(c)))
                    .append(" |");
        }
        return sb.toString();
    }

    private String formatSeparator(int width, Alignment alignment) {
        return switch (alignment) {
            case RIGHT -> " " + "-".repeat(width) + ":";
            case CENTER -> ":" + "-".repeat(width) + ":";
            case LEFT -> " " + "-".repeat(width) + " ";
        };
    }

    private String pad(String text, int width, Alignment alignment) {
        int diff = width - text.length();
        if (diff <= 0) {
            return text;
        }
        return switch (alignment) {
            case RIGHT -> " ".repeat(diff) + text;
            case CENTER -> {
                int left = diff / 2;
                int right = diff - left;
                yield " ".repeat(left) + text + " ".repeat(right);
            }
            case LEFT -> text + " ".repeat(diff);
        };
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Table table = (Table) o;
        return Objects.equals(rows, table.rows)
                && Objects.equals(alignments, table.alignments);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows, alignments);
    }

    public static class Row extends Element {
        private final List<Element> cells;

        public Row(List<Element> cells) {
            this.cells = List.copyOf(cells);
        }

        @Override
        public String serialize() {
            StringBuilder sb = new StringBuilder("|");
            for (Element cell : cells) {
                sb.append(" ").append(cell.serialize()).append(" |");
            }
            return sb.toString();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Row row = (Row) o;
            return Objects.equals(cells, row.cells);
        }

        @Override
        public int hashCode() {
            return Objects.hash(cells);
        }
    }

    public static class Builder {
        private final List<Row> rows = new ArrayList<>();
        private final List<Alignment> alignments = new ArrayList<>();
        private int rowLimit = -1;

        public Builder withAlignments(Alignment... alignments) {
            this.alignments.clear();
            this.alignments.addAll(Arrays.asList(alignments));
            return this;
        }

        public Builder withRowLimit(int rowLimit) {
            if (rowLimit < 1) {
                throw new IllegalArgumentException("Row limit must be at least 1");
            }
            this.rowLimit = rowLimit;
            return this;
        }

        public Builder addRow(Object... values) {
            List<Element> cells = new ArrayList<>(values.length);
            for (Object value : values) {
                cells.add(toElement(value));
            }
            rows.add(new Row(cells));
            return this;
        }

        public Table build() {
            List<Row> resultRows = (rowLimit > 0 && rows.size() > rowLimit)
                    ? rows.subList(0, rowLimit)
                    : rows;
            return new Table(resultRows, alignments);
        }
    }
}
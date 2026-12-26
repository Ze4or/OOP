package ru.nsu.batyaev;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class Quote extends Element {

    private final List<Element> lines;

    public Quote(List<Element> lines) {
        this.lines = List.copyOf(lines);
    }

    @Override
    public String serialize() {
        if (lines.isEmpty()) {
            return "";
        }
        String joined = lines.stream()
                .map(Element::serialize)
                .collect(Collectors.joining("\n"));
        return Arrays.stream(joined.split("\n", -1))
                .map(line -> line.isEmpty() ? ">" : "> " + line)
                .collect(Collectors.joining("\n"));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Quote quote = (Quote) o;
        return Objects.equals(lines, quote.lines);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lines);
    }

    public static class Builder {
        private final List<Element> lines = new ArrayList<>();

        public Builder addLine(Object line) {
            lines.add(toElement(line));
            return this;
        }

        public Quote build() {
            return new Quote(lines);
        }
    }
}

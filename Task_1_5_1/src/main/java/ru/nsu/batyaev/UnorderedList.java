package ru.nsu.batyaev;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class UnorderedList extends MarkdownList {

    private final char marker;

    public UnorderedList(List<Element> items, char marker) {
        super(items);
        if (marker != '-' && marker != '*' && marker != '+') {
            throw new IllegalArgumentException("Marker must be '-', '*' or '+'");
        }
        this.marker = marker;
    }

    @Override
    public String serialize() {
        StringBuilder sb = new StringBuilder();
        String prefix = marker + " ";
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append("\n");
            Element item = items.get(i);
            if (item instanceof MarkdownList) {
                sb.append("  ").append(item.serialize().replace("\n", "\n  "));
            } else {
                sb.append(prefix).append(item.serialize().replace("\n", "\n  "));
            }
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UnorderedList that = (UnorderedList) o;
        return marker == that.marker && Objects.equals(items, that.items);
    }

    @Override
    public int hashCode() {
        return Objects.hash(items, marker);
    }

    public static class Builder {
        private final List<Element> items = new ArrayList<>();
        private char marker = '-';

        public Builder withMarker(char marker) {
            this.marker = marker;
            return this;
        }

        public Builder addItem(Object item) {
            items.add(toElement(item));
            return this;
        }

        public Builder addItems(Object... values) {
            for (Object value : values) {
                addItem(value);
            }
            return this;
        }

        public UnorderedList build() {
            return new UnorderedList(items, marker);
        }
    }
}

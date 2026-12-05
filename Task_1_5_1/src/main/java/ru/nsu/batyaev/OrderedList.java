package ru.nsu.batyaev;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class OrderedList extends MarkdownList {

    private final int startIndex;

    public OrderedList(List<Element> items, int startIndex) {
        super(items);
        this.startIndex = startIndex;
    }

    @Override
    public String serialize() {
        StringBuilder sb = new StringBuilder();
        int index = startIndex;
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append("\n");
            Element item = items.get(i);
            if (item instanceof MarkdownList) {
                sb.append("   ").append(item.serialize().replace("\n", "\n   "));
            } else {
                String prefix = (index++) + ". ";
                String indent = " ".repeat(prefix.length());
                sb.append(prefix).append(item.serialize().replace("\n", "\n" + indent));
            }
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderedList that = (OrderedList) o;
        return startIndex == that.startIndex && Objects.equals(items, that.items);
    }

    @Override
    public int hashCode() {
        return Objects.hash(items, startIndex);
    }

    public static class Builder {
        private final List<Element> items = new ArrayList<>();
        private int startIndex = 1;

        public Builder withStartIndex(int startIndex) {
            this.startIndex = startIndex;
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

        public OrderedList build() {
            return new OrderedList(items, startIndex);
        }
    }
}

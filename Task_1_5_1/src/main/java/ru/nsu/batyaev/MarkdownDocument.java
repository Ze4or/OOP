package ru.nsu.batyaev;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class MarkdownDocument extends Element {

    private final List<Element> elements;

    public MarkdownDocument(List<Element> elements) {
        this.elements = List.copyOf(elements);
    }

    @Override
    public String serialize() {
        return elements.stream()
                .map(Element::serialize)
                .collect(Collectors.joining("\n\n"));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MarkdownDocument that = (MarkdownDocument) o;
        return Objects.equals(elements, that.elements);
    }

    @Override
    public int hashCode() {
        return Objects.hash(elements);
    }

    public static class Builder {
        private final List<Element> elements = new ArrayList<>();

        public Builder add(Element element) {
            elements.add(Objects.requireNonNull(element));
            return this;
        }

        public MarkdownDocument build() {
            return new MarkdownDocument(elements);
        }
    }
}

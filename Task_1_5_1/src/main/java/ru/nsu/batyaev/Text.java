package ru.nsu.batyaev;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class Text extends Element {

    protected final Object value;

    public Text(Object value) {
        if (value == null) {
            this.value = "";
        } else if (value instanceof Element) {
            this.value = value;
        } else {
            this.value = String.valueOf(value);
        }
    }

    @Override
    public String serialize() {
        return value instanceof Element element ? element.serialize() : value.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Text other = (Text) o;
        return Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), value);
    }

    public static class Bold extends Text {
        public Bold(Object value) {
            super(value);
        }

        @Override
        public String serialize() {
            return "**" + super.serialize() + "**";
        }
    }

    public static class Italic extends Text {
        public Italic(Object value) {
            super(value);
        }

        @Override
        public String serialize() {
            return "*" + super.serialize() + "*";
        }
    }

    public static class StrikeThrough extends Text {
        public StrikeThrough(Object value) {
            super(value);
        }

        @Override
        public String serialize() {
            return "~~" + super.serialize() + "~~";
        }
    }

    public static class InlineCode extends Text {
        public InlineCode(Object value) {
            super(value);
        }

        @Override
        public String serialize() {
            return "`" + super.serialize() + "`";
        }
    }

    public static class Composite extends Text {
        private final List<Element> parts;

        public Composite(List<Element> parts) {
            super("");
            this.parts = List.copyOf(parts);
        }

        @Override
        public String serialize() {
            return parts.stream()
                    .map(Element::serialize)
                    .collect(Collectors.joining());
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Composite other = (Composite) o;
            return Objects.equals(parts, other.parts);
        }

        @Override
        public int hashCode() {
            return Objects.hash(parts);
        }
    }

    public static class Builder {
        private final List<Element> parts = new ArrayList<>();

        public Builder append(Object value) {
            parts.add(toElement(value));
            return this;
        }

        public Builder bold(Object value) {
            parts.add(new Bold(value));
            return this;
        }

        public Builder italic(Object value) {
            parts.add(new Italic(value));
            return this;
        }

        public Builder strikeThrough(Object value) {
            parts.add(new StrikeThrough(value));
            return this;
        }

        public Builder inlineCode(Object value) {
            parts.add(new InlineCode(value));
            return this;
        }

        public Composite build() {
            return new Composite(parts);
        }
    }
}

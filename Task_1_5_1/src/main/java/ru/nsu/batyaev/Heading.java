package ru.nsu.batyaev;

import java.util.Objects;

public class Heading extends Element {

    private final int level;
    private final Element content;

    public Heading(int level, Object content) {
        if (level < 1 || level > 6) {
            throw new IllegalArgumentException("Heading level must be between 1 and 6");
        }
        this.level = level;
        this.content = toElement(content);
    }

    @Override
    public String serialize() {
        return "#".repeat(level) + " " + content.serialize();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Heading heading = (Heading) o;
        return level == heading.level && Objects.equals(content, heading.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(level, content);
    }

    public static class Builder {
        private int level = 1;
        private Object content = "";

        public Builder withLevel(int level) {
            this.level = level;
            return this;
        }

        public Builder withContent(Object content) {
            this.content = content;
            return this;
        }

        public Heading build() {
            return new Heading(level, content);
        }
    }
}
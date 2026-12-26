package ru.nsu.batyaev;

import java.util.Objects;

public class Link extends Element {

    protected final Element text;
    protected final String url;
    protected final String title;

    public Link(Object text, String url, String title) {
        this.text = toElement(text);
        this.url = Objects.requireNonNull(url, "URL must not be null");
        this.title = title;
    }

    public Link(Object text, String url) {
        this(text, url, null);
    }

    @Override
    public String serialize() {
        if (title == null || title.isEmpty()) {
            return "[" + text.serialize() + "](" + url + ")";
        }
        return "[" + text.serialize() + "](" + url + " \"" + title + "\")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Link link = (Link) o;
        return Objects.equals(text, link.text)
                && Objects.equals(url, link.url)
                && Objects.equals(title, link.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), text, url, title);
    }

    public static class Builder {
        private Object text = "";
        private String url;
        private String title;

        public Builder withText(Object text) {
            this.text = text;
            return this;
        }

        public Builder withUrl(String url) {
            this.url = url;
            return this;
        }

        public Builder withTitle(String title) {
            this.title = title;
            return this;
        }

        public Link build() {
            return new Link(text, url, title);
        }
    }
}

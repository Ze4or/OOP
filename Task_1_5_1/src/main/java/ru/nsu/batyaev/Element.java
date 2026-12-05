package ru.nsu.batyaev;

public abstract class Element {

    public abstract String serialize();

    @Override
    public String toString() {
        return serialize();
    }

    @Override
    public abstract boolean equals(Object o);

    @Override
    public abstract int hashCode();

    protected static Element toElement(Object value) {
        if (value == null) {
            return new Text("");
        }
        if (value instanceof Element element) {
            return element;
        }
        return new Text(String.valueOf(value));
    }
}

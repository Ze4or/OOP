package ru.nsu.batyaev;

import java.util.List;

public abstract class MarkdownList extends Element {

    protected final List<Element> items;

    protected MarkdownList(List<Element> items) {
        this.items = List.copyOf(items);
    }
}

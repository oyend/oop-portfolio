package com.oyend.portfolio.render;

import java.util.List;
import java.util.stream.Collectors;

public interface HtmlRenderer<T> {

    String render(T item);

    default String renderAll(List<T> items) {
        return items.stream().map(this::render).collect(Collectors.joining("\n"));
    }
}
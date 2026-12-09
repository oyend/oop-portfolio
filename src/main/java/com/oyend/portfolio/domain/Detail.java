package com.oyend.portfolio.domain;

import java.util.List;

public record Detail(String label, String text, List<String> children) {
    public Detail {
        if (text == null || text.isBlank())
            throw new InvalidPortfolioException("상세 항목 내용은 비어 있을 수 없습니다");
        if (label != null && label.isBlank()) label = null;
        children = (children == null) ? List.of() : List.copyOf(children);
    }
}
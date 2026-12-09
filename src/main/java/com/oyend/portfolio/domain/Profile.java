package com.oyend.portfolio.domain;

import java.util.List;

public record Profile(String role, String name, List<String> intro, Link github) {
    public Profile {
        if (name == null || name.isBlank())
            throw new InvalidPortfolioException("이름은 비어 있을 수 없습니다");
        intro = (intro == null) ? List.of() : List.copyOf(intro);
    }
}
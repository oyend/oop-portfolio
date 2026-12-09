package com.oyend.portfolio.loader;

import java.util.List;

public class PortfolioLoadException extends RuntimeException {
    private final List<String> errors;

    public PortfolioLoadException(List<String> errors) {
        super("포트폴리오 데이터 오류 " + errors.size() + "건:\n - " + String.join("\n - ", errors));
        this.errors = List.copyOf(errors);
    }

    public List<String> errors() {
        return errors;
    }
}
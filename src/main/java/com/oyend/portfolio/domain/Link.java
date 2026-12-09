package com.oyend.portfolio.domain;

import java.net.URI;

public record Link(String label, String url) {

    public Link {
        if (label == null || label.isBlank()) {
            throw new InvalidPortfolioException("링크 이름은 비어 있을 수 없습니다");
        }
        if (url == null || !isHttpUrl(url)) {
            throw new InvalidPortfolioException("링크 주소는 http(s)로 시작해야 합니다: " + url);
        }
        label = label.strip();
    }

    private static boolean isHttpUrl(String url) {
        try {
            String scheme = URI.create(url).getScheme();
            return "http".equals(scheme) || "https".equals(scheme);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
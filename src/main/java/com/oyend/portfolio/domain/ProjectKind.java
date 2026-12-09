package com.oyend.portfolio.domain;

public enum ProjectKind {
    SERVICE, MOCKUP;

    /** JSON 값이 없으면 SERVICE, 모르는 값이면 거부 */
    public static ProjectKind from(String value) {
        if (value == null) return SERVICE;
        try {
            return valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new InvalidPortfolioException("알 수 없는 프로젝트 종류: " + value);
        }
    }
}
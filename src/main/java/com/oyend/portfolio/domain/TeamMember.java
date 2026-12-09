package com.oyend.portfolio.domain;

public record TeamMember(String role, int count) {
    public TeamMember {
        if (count < 1) throw new InvalidPortfolioException("인원은 1명 이상이어야 합니다: " + count);
        if (role != null && role.isBlank()) role = null;
    }
    public String display() {
        return (role == null ? "" : role + " ") + count + "명";
    }
}

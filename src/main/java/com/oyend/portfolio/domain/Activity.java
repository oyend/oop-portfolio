package com.oyend.portfolio.domain;

import java.util.List;

public record Activity(String title, Period period, String note, List<Detail> details) {

    public Activity {
        if (title == null || title.isBlank())
            throw new InvalidPortfolioException("활동 제목은 비어 있을 수 없습니다");
        if (period == null)
            throw new InvalidPortfolioException("기간은 필수입니다: " + title);
        title = title.strip();
        details = (details == null) ? List.of() : List.copyOf(details);
    }

    public List<Badge> badges() {
        return period.isOngoing()
                ? List.of(new Badge(BadgeType.ONGOING, "진행 중"))
                : List.of();
    }
}
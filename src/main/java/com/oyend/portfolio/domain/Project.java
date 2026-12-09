package com.oyend.portfolio.domain;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public record Project(
        String title, String event, Period period, TeamComposition team,
        String award, ProjectKind kind, String slogan, String summary,
        List<Detail> details, List<String> tags, List<Link> links) {

    public Project {
        if (title == null || title.isBlank())
            throw new InvalidPortfolioException("프로젝트 제목은 비어 있을 수 없습니다");
        if (period == null)
            throw new InvalidPortfolioException("기간은 필수입니다: " + title);
        if (summary == null || summary.isBlank())
            throw new InvalidPortfolioException("소개는 비어 있을 수 없습니다: " + title);

        title = title.strip();
        kind = (kind == null) ? ProjectKind.SERVICE : kind;
        details = (details == null) ? List.of() : List.copyOf(details);
        links = (links == null) ? List.of() : List.copyOf(links);
        tags = (tags == null) ? List.of()
                : List.copyOf(new LinkedHashSet<>(tags));   // 중복 제거, 입력 순서 유지
    }

    public List<Badge> badges() {
        List<Badge> badges = new ArrayList<>();
        if (period.isOngoing()) badges.add(new Badge(BadgeType.ONGOING, "진행 중"));
        if (award != null && !award.isBlank()) badges.add(new Badge(BadgeType.AWARD, award));
        if (kind == ProjectKind.MOCKUP) badges.add(new Badge(BadgeType.MOCKUP, "목업"));
        return List.copyOf(badges);
    }

    public boolean hasTag(String tag) {
        return tags.contains(tag);
    }
}
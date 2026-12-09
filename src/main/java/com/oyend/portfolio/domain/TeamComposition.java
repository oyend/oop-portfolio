package com.oyend.portfolio.domain;

import java.util.List;
import java.util.stream.Collectors;

public record TeamComposition(List<TeamMember> members) {
    public TeamComposition {
        if (members == null || members.isEmpty())
            throw new InvalidPortfolioException("팀 구성은 최소 1개 이상이어야 합니다");
        members = List.copyOf(members);
    }
    /** "기획 1명/프론트엔드 1명/백엔드 3명" 또는 "4명" */
    public String display() {
        return members.stream().map(TeamMember::display).collect(Collectors.joining("/"));
    }
}
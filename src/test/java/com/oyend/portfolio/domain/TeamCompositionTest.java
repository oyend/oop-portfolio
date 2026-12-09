package com.oyend.portfolio.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TeamCompositionTest {

    @Test
    void 역할별_인원을_슬래시로_이어_표시한다() {
        TeamComposition team = new TeamComposition(List.of(
                new TeamMember("기획", 1),
                new TeamMember("프론트엔드", 1),
                new TeamMember("백엔드", 3)));
        assertEquals("기획 1명/프론트엔드 1명/백엔드 3명", team.display());
    }

    @Test
    void 역할이_없으면_인원만_표시한다() {
        TeamComposition team = new TeamComposition(List.of(new TeamMember(null, 4)));
        assertEquals("4명", team.display());
    }

    @Test
    void 인원이_0명이면_거부한다() {
        assertThrows(InvalidPortfolioException.class, () -> new TeamMember("백엔드", 0));
    }

    @Test
    void 팀_구성이_비어_있으면_거부한다() {
        assertThrows(InvalidPortfolioException.class, () -> new TeamComposition(List.of()));
    }
}
package com.oyend.portfolio.domain;

import java.util.List;

class Fixtures {

    static TeamComposition team() {
        return new TeamComposition(List.of(new TeamMember("백엔드", 3)));
    }

    static Project project(String title, String start, String end) {
        return project(title, start, end, null, ProjectKind.SERVICE, List.of("Java"));
    }

    static Project project(String title, String start, String end,
                           String award, ProjectKind kind, List<String> tags) {
        return new Project(title, "테스트 행사", Period.parse(start, end), team(),
                award, kind, null, "소개", List.of(), tags, List.of());
    }
}
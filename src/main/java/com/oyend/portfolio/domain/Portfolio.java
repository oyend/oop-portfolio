package com.oyend.portfolio.domain;

import java.util.*;

public class Portfolio {

    private static final Comparator<Project> LATEST_FIRST =
            Comparator.comparing((Project p) -> p.period().start()).reversed();

    private final List<Project> projects;
    private final List<Activity> activities;

    public Portfolio(List<Project> projects, List<Activity> activities) {
        this.projects = List.copyOf(projects);
        this.activities = List.copyOf(activities);
        rejectDuplicateTitles();
    }

    private void rejectDuplicateTitles() {
        Set<String> seen = new HashSet<>();
        for (Project p : projects) {
            if (!seen.add(p.title()))
                throw new InvalidPortfolioException("프로젝트 제목이 중복됩니다: " + p.title());
        }
    }

    /** 시작월 최신순. 같은 달이면 입력 순서 유지 */
    public List<Project> projectsLatestFirst() {
        List<Project> sorted = new ArrayList<>(projects);
        sorted.sort(LATEST_FIRST);
        return List.copyOf(sorted);
    }

    public List<Activity> activities() {
        return activities;
    }
}
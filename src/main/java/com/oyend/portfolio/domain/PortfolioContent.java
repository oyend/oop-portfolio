package com.oyend.portfolio.domain;

import java.util.List;

public record PortfolioContent(Profile profile, List<String> techStack, Portfolio portfolio) {
    public PortfolioContent {
        techStack = List.copyOf(techStack);
    }
}
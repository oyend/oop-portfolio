package com.oyend.portfolio;

import com.oyend.portfolio.domain.PortfolioContent;
import com.oyend.portfolio.loader.PortfolioLoadException;
import com.oyend.portfolio.loader.PortfolioLoader;

import java.nio.file.Path;

public class PortfolioGenerator {
    public static void main(String[] args) {
        try {
            PortfolioContent content = new PortfolioLoader()
                    .load(Path.of("src/main/resources/portfolio.json"));
            System.out.println("프로젝트 " + content.portfolio().projectsLatestFirst().size() + "개, "
                    + "활동 " + content.portfolio().activities().size() + "개 로드 완료");
            content.portfolio().projectsLatestFirst()
                    .forEach(p -> System.out.println(" - " + p.title() + " " + p.period().display() + " " + p.badges()));
        } catch (PortfolioLoadException e) {
            System.err.println(e.getMessage());
        }
    }
}
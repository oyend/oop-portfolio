package com.oyend.portfolio;

import com.oyend.portfolio.loader.PortfolioLoadException;
import com.oyend.portfolio.loader.PortfolioLoader;
import com.oyend.portfolio.render.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PortfolioGeneratorTest {

    @TempDir
    Path dir;

    private PortfolioGenerator generator() throws IOException {
        String template = Files.readString(Path.of("src/main/resources/template.html"));
        BadgeRenderer badge = new BadgeRenderer();
        DetailRenderer detail = new DetailRenderer();
        return new PortfolioGenerator(new PortfolioLoader(), new PageAssembler(template,
                new ProfileRenderer(), new TechStackRenderer(),
                new ActivityCardRenderer(badge, detail), new ProjectCardRenderer(badge, detail)));
    }

    @Test
    void 정상_데이터면_HTML_파일을_생성한다() throws IOException {
        Path output = dir.resolve("out/index.html");

        generator().generate(Path.of("src/main/resources/portfolio.json"), output);

        assertTrue(Files.exists(output));
        assertTrue(Files.readString(output).contains("이리로"));
    }

    @Test
    void 데이터에_오류가_있으면_기존_파일을_덮어쓰지_않는다() throws IOException {
        Path output = dir.resolve("index.html");
        Files.writeString(output, "기존의 유효한 페이지");

        Path badInput = dir.resolve("bad.json");
        Files.writeString(badInput, """
            { "profile": { "name": "김지우" }, "techStack": [], "activities": [],
              "projects": [ { "title": "", "period": { "start": "2026-08", "end": "2026-07" },
                              "team": [ { "count": 1 } ], "summary": "소개" } ] }
            """);

        assertThrows(PortfolioLoadException.class, () -> generator().generate(badInput, output));
        assertEquals("기존의 유효한 페이지", Files.readString(output));
    }
}
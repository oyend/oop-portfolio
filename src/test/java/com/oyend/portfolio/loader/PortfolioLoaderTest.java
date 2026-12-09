package com.oyend.portfolio.loader;

import com.oyend.portfolio.domain.PortfolioContent;
import com.oyend.portfolio.domain.Project;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PortfolioLoaderTest {

    private final PortfolioLoader loader = new PortfolioLoader();

    // ── 테스트용 JSON 조립 헬퍼 ──────────────────────

    /** 필수 필드만 갖춘 프로젝트 하나. end가 null이면 진행 중 */
    private static String project(String title, String start, String end) {
        return """
            { "title": "%s",
              "period": { "start": "%s", "end": %s },
              "team": [ { "count": 3 } ],
              "summary": "소개" }
            """.formatted(title, start, end == null ? "null" : "\"" + end + "\"");
    }

    private static String json(String... projects) {
        return """
            { "profile": { "name": "김지우" },
              "techStack": ["Java"],
              "activities": [],
              "projects": [ %s ] }
            """.formatted(String.join(",", projects));
    }

    // ── 정상 동작 ──────────────────────────────────

    @Test
    void 실제_포트폴리오_파일을_읽는다() {
        PortfolioContent content = loader.load(Path.of("src/main/resources/portfolio.json"));

        assertEquals("김지우", content.profile().name());
        assertEquals(10, content.techStack().size());
        assertEquals(2, content.portfolio().activities().size());

        List<String> titles = content.portfolio().projectsLatestFirst()
                .stream().map(Project::title).toList();
        assertEquals(List.of("이리로", "TOKI", "RoutineFit",
                "스멘이 (Stock Mentor)", "NEOLIZ", "Type Defender"), titles);
    }

    @Test
    void 선택_필드가_없어도_필수_필드만_있으면_읽는다() {
        PortfolioContent content = loader.parse(json(project("A", "2026-04", "2026-06")));

        Project a = content.portfolio().projectsLatestFirst().get(0);
        assertNull(a.slogan());
        assertTrue(a.links().isEmpty());
        assertTrue(a.badges().isEmpty());
    }

    @Test
    void 새_프로젝트를_추가하면_코드_수정_없이_목록에_반영된다() {
        PortfolioContent content = loader.parse(json(
                project("A", "2026-04", "2026-06"),
                project("새 프로젝트", "2026-12", null)));

        List<Project> projects = content.portfolio().projectsLatestFirst();
        assertEquals(2, projects.size());
        assertEquals("새 프로젝트", projects.get(0).title());   // 최신이라 맨 앞
    }

    // ── 오류 수집 ──────────────────────────────────

    @Test
    void 여러_항목의_오류를_한_번에_모아_보고한다() {
        String input = json(
                project("정상", "2026-04", "2026-06"),
                project("", "2026-04", "2026-06"),               // 제목 공백
                project("RoutineFit", "2026-07", "2026-06"));    // 기간 역전

        PortfolioLoadException e = assertThrows(PortfolioLoadException.class,
                () -> loader.parse(input));

        assertEquals(2, e.errors().size());
        assertTrue(e.errors().get(0).startsWith("projects[1]"));
        assertTrue(e.errors().get(1).startsWith("projects[2] RoutineFit"));
        assertTrue(e.errors().get(1).contains("종료가 시작보다 빠릅니다"));
    }

    @Test
    void 서로_다른_섹션의_오류도_함께_모은다() {
        String input = """
            { "profile": { "name": "" },
              "techStack": [],
              "activities": [ { "title": "봉사", "period": { "start": "2026-13" } } ],
              "projects": [] }
            """;

        PortfolioLoadException e = assertThrows(PortfolioLoadException.class,
                () -> loader.parse(input));

        assertEquals(2, e.errors().size());
        assertTrue(e.errors().get(0).startsWith("profile"));
        assertTrue(e.errors().get(1).startsWith("activities[0] 봉사"));
    }

    @Test
    void 제목이_중복되면_항목_간_규칙_오류로_보고한다() {
        PortfolioLoadException e = assertThrows(PortfolioLoadException.class,
                () -> loader.parse(json(
                        project("TOKI", "2026-10", "2026-11"),
                        project("TOKI", "2026-04", "2026-06"))));

        assertEquals(1, e.errors().size());
        assertTrue(e.errors().get(0).contains("중복"));
    }

    @Test
    void 알_수_없는_종류는_거부한다() {
        String input = json("""
            { "title": "A", "period": { "start": "2026-04" },
              "team": [ { "count": 1 } ], "summary": "소개", "kind": "PROTOTYPE" }
            """);

        PortfolioLoadException e = assertThrows(PortfolioLoadException.class,
                () -> loader.parse(input));
        assertTrue(e.errors().get(0).contains("PROTOTYPE"));
    }

    // ── 경계: 구조 자체가 잘못된 입력 ──────────────────

    @Test
    void JSON_문법이_틀리면_한_건으로_보고한다() {
        PortfolioLoadException e = assertThrows(PortfolioLoadException.class,
                () -> loader.parse("{ \"projects\": [ "));

        assertEquals(1, e.errors().size());
        assertTrue(e.errors().get(0).startsWith("JSON 문법 오류"));
    }

    @Test
    void projects_배열이_없으면_거부한다() {
        String input = """
            { "profile": { "name": "김지우" }, "activities": [] }
            """;

        PortfolioLoadException e = assertThrows(PortfolioLoadException.class,
                () -> loader.parse(input));
        assertTrue(e.errors().contains("projects: 배열이 필요합니다"));
    }

    @Test
    void 파일이_없으면_거부한다() {
        assertThrows(PortfolioLoadException.class,
                () -> loader.load(Path.of("없는파일.json")));
    }
}
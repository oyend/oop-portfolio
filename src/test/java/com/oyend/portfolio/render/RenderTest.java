package com.oyend.portfolio.render;

import com.oyend.portfolio.domain.*;
import com.oyend.portfolio.loader.PortfolioLoader;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RenderTest {

    private final BadgeRenderer badge = new BadgeRenderer();
    private final DetailRenderer detail = new DetailRenderer();

    @Test
    void 데이터_속_특수문자는_이스케이프된다() {
        String html = detail.render(new Detail("역할", "루틴 관리 페이지 & <마이페이지>", null));
        assertTrue(html.contains("루틴 관리 페이지 &amp; &lt;마이페이지&gt;"));
        assertFalse(html.contains("<마이페이지>"));
    }

    @Test
    void 배지_종류에_맞는_CSS_클래스를_붙인다() {
        assertEquals("<span class=\"badge progress\">진행 중</span>",
                badge.render(new Badge(BadgeType.ONGOING, "진행 중")));
        assertEquals("<span class=\"badge award\">최우수상</span>",
                badge.render(new Badge(BadgeType.AWARD, "최우수상")));
    }

    @Test
    void 슬로건이_없으면_강조_문구를_넣지_않는다() {
        Project p = new Project("스멘이", "아이디어톤", Period.parse("2026-05", "2026-05"),
                new TeamComposition(List.of(new TeamMember(null, 4))),
                null, ProjectKind.MOCKUP, null, "소개", List.of(), List.of(), List.of());

        String html = new ProjectCardRenderer(badge, detail).render(p);
        assertFalse(html.contains("<strong>\""));
        assertTrue(html.contains("<div class=\"meta\">아이디어톤 · 2026.05 · 4명</div>"));
        assertTrue(html.contains("badge mockup"));
    }

    @Test
    void 실제_데이터로_페이지를_조립하면_자리표시자가_남지_않는다() throws IOException {
        PortfolioContent content = new PortfolioLoader().load(Path.of("src/main/resources/portfolio.json"));
        String template = Files.readString(Path.of("src/main/resources/template.html"));

        String page = assembler(template).assemble(content);

        assertFalse(page.contains("{{"));
        assertEquals(8, page.split("<div class=\"card\">", -1).length - 1);   // 활동 2 + 프로젝트 6
        assertTrue(page.contains("<title>김지우 | Backend Portfolio</title>"));
    }

    @Test
    void 템플릿에_자리표시자가_빠지면_거부한다() {
        assertThrows(IllegalArgumentException.class,
                () -> assembler("<html>{{name}}{{header}}</html>"));
    }

    private PageAssembler assembler(String template) {
        return new PageAssembler(template,
                new ProfileRenderer(), new TechStackRenderer(),
                new ActivityCardRenderer(badge, detail),
                new ProjectCardRenderer(badge, detail));
    }
}
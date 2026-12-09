package com.oyend.portfolio.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.oyend.portfolio.domain.Fixtures.project;
import static org.junit.jupiter.api.Assertions.*;

class ProjectTest {

    // ── 배지는 상태에서 계산된다 ──
    @Test
    void 종료가_없으면_진행_중_배지가_붙는다() {
        Project p = project("A", "2026-08", null);
        assertEquals(List.of(new Badge(BadgeType.ONGOING, "진행 중")), p.badges());
    }

    @Test
    void 종료된_일반_프로젝트는_배지가_없다() {
        assertTrue(project("A", "2026-04", "2026-06").badges().isEmpty());
    }

    @Test
    void 수상_정보가_있으면_수상_배지가_붙는다() {
        Project p = project("이리로", "2026-11", "2026-11", "최우수상", ProjectKind.SERVICE, List.of());
        assertEquals(List.of(new Badge(BadgeType.AWARD, "최우수상")), p.badges());
    }

    @Test
    void 목업이면_목업_배지가_붙는다() {
        Project p = project("스멘이", "2026-05", "2026-05", null, ProjectKind.MOCKUP, List.of());
        assertEquals(List.of(new Badge(BadgeType.MOCKUP, "목업")), p.badges());
    }

    @Test
    void 반환된_배지_목록은_수정할_수_없다() {
        Project p = project("A", "2026-08", null);
        assertThrows(UnsupportedOperationException.class,
                () -> p.badges().add(new Badge(BadgeType.AWARD, "조작")));
    }

    // ── 생성 규칙 ──
    @Test
    void 제목이_공백이면_거부한다() {
        assertThrows(InvalidPortfolioException.class, () -> project("   ", "2026-04", "2026-06"));
    }

    @Test
    void 제목_앞뒤_공백은_제거된다() {
        assertEquals("TOKI", project("  TOKI ", "2026-10", "2026-11").title());
    }

    @Test
    void 태그_중복은_제거되고_입력_순서는_유지된다() {
        Project p = project("A", "2026-04", "2026-06", null, ProjectKind.SERVICE,
                List.of("Java", "Spring Boot", "Java", "MySQL"));
        assertEquals(List.of("Java", "Spring Boot", "MySQL"), p.tags());
        assertTrue(p.hasTag("MySQL"));
        assertFalse(p.hasTag("Python"));
    }

    // ── 종류 ──
    @Test
    void 종류가_없으면_SERVICE로_본다() {
        assertEquals(ProjectKind.SERVICE, ProjectKind.from(null));
    }

    @Test
    void 모르는_종류는_거부한다() {
        assertThrows(InvalidPortfolioException.class, () -> ProjectKind.from("PROTOTYPE"));
    }
}
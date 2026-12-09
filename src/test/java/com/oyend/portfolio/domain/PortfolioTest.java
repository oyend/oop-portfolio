package com.oyend.portfolio.domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.oyend.portfolio.domain.Fixtures.project;
import static org.junit.jupiter.api.Assertions.*;

class PortfolioTest {

    @Test
    void 시작월_최신순으로_정렬하고_같은_달은_입력_순서를_유지한다() {
        // 실제 포트폴리오 6개를 일부러 섞어서 입력 (NEOLIZ가 Type Defender보다 먼저)
        List<Project> shuffled = List.of(
                project("RoutineFit", "2026-07", "2026-08"),
                project("NEOLIZ", "2026-04", "2026-06"),
                project("이리로", "2026-11", "2026-11"),
                project("Type Defender", "2026-04", "2026-06"),
                project("스멘이", "2026-05", "2026-05"),
                project("TOKI", "2026-10", "2026-11"));

        List<String> titles = new Portfolio(shuffled, List.of())
                .projectsLatestFirst().stream().map(Project::title).toList();

        // 기존 index.html의 카드 순서와 동일
        assertEquals(List.of("이리로", "TOKI", "RoutineFit", "스멘이", "NEOLIZ", "Type Defender"), titles);
    }

    @Test
    void 제목이_중복되면_거부한다() {
        List<Project> dup = List.of(
                project("TOKI", "2026-10", "2026-11"),
                project("TOKI", "2026-04", "2026-06"));
        assertThrows(InvalidPortfolioException.class, () -> new Portfolio(dup, List.of()));
    }

    @Test
    void 빈_목록도_허용한다() {
        Portfolio empty = new Portfolio(List.of(), List.of());
        assertTrue(empty.projectsLatestFirst().isEmpty());
    }

    @Test
    void 반환된_목록은_수정할_수_없다() {
        Portfolio portfolio = new Portfolio(List.of(project("A", "2026-04", "2026-06")), List.of());
        assertThrows(UnsupportedOperationException.class,
                () -> portfolio.projectsLatestFirst().add(project("B", "2026-05", "2026-06")));
    }

    @Test
    void 생성에_쓴_원본_리스트를_바꿔도_포트폴리오는_영향받지_않는다() {
        List<Project> source = new ArrayList<>();
        source.add(project("A", "2026-04", "2026-06"));
        Portfolio portfolio = new Portfolio(source, List.of());

        source.add(project("B", "2026-05", "2026-06"));   // 바깥에서 몰래 추가

        assertEquals(1, portfolio.projectsLatestFirst().size());
    }
}
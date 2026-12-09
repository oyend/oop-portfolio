package com.oyend.portfolio.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PeriodTest {

    @Test
    void 종료가_없으면_진행_중이다() {
        Period period = Period.parse("2026-03", null);
        assertTrue(period.isOngoing());
        assertEquals("2026.03 ~", period.display());
    }

    @Test
    void 시작과_종료가_같은_달이면_한_번만_표시한다() {
        assertEquals("2026.11", Period.parse("2026-11", "2026-11").display());
    }

    @Test
    void 일반_기간은_시작_종료를_모두_표시한다() {
        Period period = Period.parse("2026-10", "2026-11");
        assertFalse(period.isOngoing());
        assertEquals("2026.10 ~ 2026.11", period.display());
    }

    @Test
    void 종료가_시작보다_빠르면_거부한다() {
        assertThrows(InvalidPortfolioException.class,
                () -> Period.parse("2026-08", "2026-07"));
    }

    @Test
    void 시작이_없으면_거부한다() {
        assertThrows(InvalidPortfolioException.class,
                () -> Period.parse(null, "2026-07"));
    }

    @Test
    void 형식이_잘못되면_거부한다() {
        assertThrows(InvalidPortfolioException.class,
                () -> Period.parse("2026.03", null));
        assertThrows(InvalidPortfolioException.class,
                () -> Period.parse("2026-13", null));
    }
}
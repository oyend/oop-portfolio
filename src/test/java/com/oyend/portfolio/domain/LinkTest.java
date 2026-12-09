package com.oyend.portfolio.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LinkTest {

    @Test
    void 정상_링크는_생성된다() {
        Link link = new Link("  GitHub ", "https://github.com/oyend");
        assertEquals("GitHub", link.label());   // 앞뒤 공백 제거
    }

    @Test
    void 이름이_비어_있으면_거부한다() {
        assertThrows(InvalidPortfolioException.class,
                () -> new Link("  ", "https://github.com/oyend"));
    }

    @Test
    void http가_아닌_주소는_거부한다() {
        assertThrows(InvalidPortfolioException.class,
                () -> new Link("GitHub", "github.com/oyend"));
        assertThrows(InvalidPortfolioException.class,
                () -> new Link("악성", "javascript:alert(1)"));
    }
}
package com.oyend.portfolio;

import com.oyend.portfolio.loader.PortfolioLoader;
import com.oyend.portfolio.render.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** 리팩터링 전(legacy)과 후(생성 결과)의 화면 내용이 같은지 확인 */
class LegacyComparisonTest {

    private static final Path JSON = Path.of("src/main/resources/portfolio.json");

    @TempDir Path dir;
    private Document legacy;
    private Document generated;

    /** 카드 하나에서 화면에 보이는 정보만 추린 것 */
    record CardView(String heading, String meta, List<String> paragraphs,
                    List<String> items, List<String> tags, List<String> links) {

        static CardView of(Element card) {
            return new CardView(
                    card.selectFirst("h3").text(),
                    textOf(card.selectFirst(".meta")),
                    card.select("> p").eachText(),
                    card.select("li").eachText(),
                    card.select(".tags span").eachText(),
                    card.select(".links a").eachAttr("href"));
        }

        private static String textOf(Element e) {
            return e == null ? "" : e.text();
        }
    }

    @BeforeEach
    void setUp() throws IOException {
        legacy = Jsoup.parse(Files.readString(Path.of("legacy/index.html")));
        generated = Jsoup.parse(generate(JSON));
    }

    private String generate(Path input) throws IOException {
        Path output = dir.resolve("index.html");
        String template = Files.readString(Path.of("src/main/resources/template.html"));
        BadgeRenderer badge = new BadgeRenderer();
        DetailRenderer detail = new DetailRenderer();
        new PortfolioGenerator(new PortfolioLoader(), new PageAssembler(template,
                new ProfileRenderer(), new TechStackRenderer(),
                new ActivityCardRenderer(badge, detail), new ProjectCardRenderer(badge, detail)))
                .generate(input, output);
        return Files.readString(output);
    }

    private static List<CardView> cards(Document doc) {
        return doc.select(".card").stream().map(CardView::of).toList();
    }

    // ── 리팩터링 전후 동작 유지 ─────────────────────────

    @Test
    void 카드_8개의_제목_배지_기간_소개_상세_태그_링크가_모두_같다() {
        assertEquals(cards(legacy), cards(generated));
    }

    @Test
    void 상단_소개와_기술_스택이_같다() {
        assertEquals(legacy.selectFirst("header").text(), generated.selectFirst("header").text());
        assertEquals(legacy.select("header a").attr("href"), generated.select("header a").attr("href"));
        assertEquals(legacy.select(".stack span").eachText(), generated.select(".stack span").eachText());
    }

    @Test
    void 페이지_제목과_섹션_구성과_스타일이_같다() {
        assertEquals(legacy.title(), generated.title());
        assertEquals(legacy.select("h2").eachText(), generated.select("h2").eachText());
        assertEquals(css(legacy), css(generated));
        assertEquals(legacy.selectFirst("footer").text(), generated.selectFirst("footer").text());
    }

    private static String css(Document doc) {
        return doc.selectFirst("style").data().replaceAll("\\s+", " ").strip();
    }

    // ── 게시본이 최신 상태인지 ─────────────────────────

    @Test
    void 커밋된_docs_index_html이_현재_데이터로_생성한_결과와_같다() throws IOException {
        String committed = Files.readString(Path.of("docs/index.html"));
        assertEquals(generate(JSON), committed,
                "portfolio.json이나 코드를 바꾼 뒤 ./gradlew run 을 다시 실행하세요");
    }

    // ── 확장: 새 항목 추가 ─────────────────────────────

    @Test
    void JSON에_프로젝트를_추가하면_코드_수정_없이_카드가_늘어난다() throws IOException {
        String newProject = """
            { "title": "새 프로젝트",
              "event": "테스트 행사",
              "period": { "start": "2026-12", "end": null },
              "team": [ { "role": "백엔드", "count": 1 } ],
              "summary": "확장 확인용 프로젝트",
              "tags": ["Java"] },
            """;
        String json = Files.readString(JSON).replace("\"projects\": [", "\"projects\": [" + newProject);
        Path input = dir.resolve("extended.json");
        Files.writeString(input, json);

        Document doc = Jsoup.parse(generate(input));

        assertEquals(9, doc.select(".card").size());
        Element firstProject = doc.select("section").get(2).selectFirst(".card");
        assertEquals("새 프로젝트 진행 중", firstProject.selectFirst("h3").text());   // 최신이라 맨 앞 + 배지 자동
    }
}
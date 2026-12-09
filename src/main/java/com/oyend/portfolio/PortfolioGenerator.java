package com.oyend.portfolio;

import com.oyend.portfolio.domain.PortfolioContent;
import com.oyend.portfolio.loader.PortfolioLoadException;
import com.oyend.portfolio.loader.PortfolioLoader;
import com.oyend.portfolio.render.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class PortfolioGenerator {

    private final PortfolioLoader loader;
    private final PageAssembler assembler;

    public PortfolioGenerator(PortfolioLoader loader, PageAssembler assembler) {
        this.loader = loader;
        this.assembler = assembler;
    }

    /** 읽기 → 검증 → 조립이 모두 성공했을 때만 파일을 쓴다 */
    public void generate(Path input, Path output) throws IOException {
        PortfolioContent content = loader.load(input);   // 오류 시 예외 → 아래로 내려가지 않음
        String html = assembler.assemble(content);
        Files.createDirectories(output.toAbsolutePath().getParent());
        Files.writeString(output, html);                 // UTF-8
    }

    public static void main(String[] args) throws IOException {
        Path input = Path.of(args.length > 0 ? args[0] : "src/main/resources/portfolio.json");
        Path output = Path.of(args.length > 1 ? args[1] : "docs/index.html");
        String template = Files.readString(Path.of("src/main/resources/template.html"));

        // 객체 조립: 누가 누구를 쓰는지 여기서 한눈에 보인다
        BadgeRenderer badge = new BadgeRenderer();
        DetailRenderer detail = new DetailRenderer();
        PageAssembler assembler = new PageAssembler(template,
                new ProfileRenderer(),
                new TechStackRenderer(),
                new ActivityCardRenderer(badge, detail),
                new ProjectCardRenderer(badge, detail));

        try {
            new PortfolioGenerator(new PortfolioLoader(), assembler).generate(input, output);
            System.out.println("생성 완료: " + output.toAbsolutePath());
        } catch (PortfolioLoadException e) {
            System.err.println(e.getMessage());
            System.err.println("생성을 중단했습니다. 기존 " + output + " 은 변경되지 않았습니다.");
            System.exit(1);
        }
    }
}
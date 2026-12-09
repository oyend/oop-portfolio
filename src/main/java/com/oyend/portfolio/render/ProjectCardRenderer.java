package com.oyend.portfolio.render;

import com.oyend.portfolio.domain.Link;
import com.oyend.portfolio.domain.Project;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ProjectCardRenderer implements HtmlRenderer<Project> {

    private final BadgeRenderer badgeRenderer;
    private final DetailRenderer detailRenderer;

    public ProjectCardRenderer(BadgeRenderer badgeRenderer, DetailRenderer detailRenderer) {
        this.badgeRenderer = badgeRenderer;
        this.detailRenderer = detailRenderer;
    }

    @Override
    public String render(Project p) {
        StringBuilder sb = new StringBuilder("<div class=\"card\">\n");

        // 제목 + 배지
        sb.append("  <h3>").append(Html.escape(p.title()));
        p.badges().forEach(b -> sb.append(" ").append(badgeRenderer.render(b)));
        sb.append("</h3>\n");

        // 메타: 행사 · 기간 · 팀
        List<String> meta = new ArrayList<>();
        if (p.event() != null) meta.add(Html.escape(p.event()));
        meta.add(p.period().display());
        meta.add(Html.escape(p.team().display()));
        sb.append("  <div class=\"meta\">").append(String.join(" · ", meta)).append("</div>\n");

        // 슬로건 + 소개
        sb.append("  <p>");
        if (p.slogan() != null) {
            sb.append("<strong>\"").append(Html.escape(p.slogan())).append("\"</strong><br>\n     ");
        }
        sb.append(Html.escape(p.summary())).append("</p>\n");

        // 상세
        if (!p.details().isEmpty()) {
            sb.append("  <ul>\n").append(detailRenderer.renderAll(p.details())).append("\n  </ul>\n");
        }

        // 태그
        if (!p.tags().isEmpty()) {
            sb.append("  <div class=\"tags\">");
            p.tags().forEach(t -> sb.append("<span>").append(Html.escape(t)).append("</span>"));
            sb.append("</div>\n");
        }

        // 링크
        if (!p.links().isEmpty()) {
            sb.append("  <div class=\"links\">\n")
                    .append(p.links().stream().map(this::link).collect(Collectors.joining("\n")))
                    .append("\n  </div>\n");
        }
        return sb.append("</div>").toString();
    }

    private String link(Link l) {
        return "    <a href=\"" + Html.escape(l.url()) + "\" target=\"_blank\">→ "
                + Html.escape(l.label()) + "</a>";
    }
}
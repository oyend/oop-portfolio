package com.oyend.portfolio.render;

import com.oyend.portfolio.domain.Profile;

import java.util.stream.Collectors;

public class ProfileRenderer implements HtmlRenderer<Profile> {

    @Override
    public String render(Profile p) {
        String intro = p.intro().stream().map(Html::escape).collect(Collectors.joining("<br>\n   "));
        StringBuilder sb = new StringBuilder("<header>\n");
        if (p.role() != null) {
            sb.append("  <div class=\"role\">").append(Html.escape(p.role())).append("</div>\n");
        }
        sb.append("  <h1>안녕하세요, ").append(Html.escape(p.name())).append("입니다.</h1>\n");
        sb.append("  <p>").append(intro).append("</p>\n");
        if (p.github() != null) {
            sb.append("  <a href=\"").append(Html.escape(p.github().url()))
                    .append("\" target=\"_blank\">").append(Html.escape(p.github().label())).append("</a>\n");
        }
        return sb.append("</header>").toString();
    }
}
package com.oyend.portfolio.render;

import com.oyend.portfolio.domain.Detail;

public class DetailRenderer implements HtmlRenderer<Detail> {

    @Override
    public String render(Detail d) {
        StringBuilder sb = new StringBuilder("    <li>");
        if (d.label() != null) {
            sb.append("<strong>").append(Html.escape(d.label())).append("</strong>: ");
        }
        sb.append(Html.escape(d.text()));
        if (!d.children().isEmpty()) {
            sb.append("\n      <ul>\n");
            d.children().forEach(c -> sb.append("        <li>").append(Html.escape(c)).append("</li>\n"));
            sb.append("      </ul>\n    ");
        }
        return sb.append("</li>").toString();
    }
}
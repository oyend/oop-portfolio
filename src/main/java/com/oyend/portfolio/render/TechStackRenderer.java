package com.oyend.portfolio.render;

import java.util.List;

public class TechStackRenderer implements HtmlRenderer<List<String>> {

    @Override
    public String render(List<String> stack) {
        StringBuilder sb = new StringBuilder("<div class=\"stack\">\n");
        stack.forEach(s -> sb.append("  <span>").append(Html.escape(s)).append("</span>\n"));
        return sb.append("</div>").toString();
    }
}
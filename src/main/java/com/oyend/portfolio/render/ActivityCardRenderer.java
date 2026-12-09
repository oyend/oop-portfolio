package com.oyend.portfolio.render;

import com.oyend.portfolio.domain.Activity;

public class ActivityCardRenderer implements HtmlRenderer<Activity> {

    private final BadgeRenderer badgeRenderer;
    private final DetailRenderer detailRenderer;

    public ActivityCardRenderer(BadgeRenderer badgeRenderer, DetailRenderer detailRenderer) {
        this.badgeRenderer = badgeRenderer;
        this.detailRenderer = detailRenderer;
    }

    @Override
    public String render(Activity a) {
        StringBuilder sb = new StringBuilder("<div class=\"card\">\n");

        sb.append("  <h3>").append(Html.escape(a.title()));
        a.badges().forEach(b -> sb.append(" ").append(badgeRenderer.render(b)));
        sb.append("</h3>\n");

        String meta = a.period().display() + (a.note() == null ? "" : " · " + Html.escape(a.note()));
        sb.append("  <div class=\"meta\">").append(meta).append("</div>\n");

        if (!a.details().isEmpty()) {
            sb.append("  <ul>\n").append(detailRenderer.renderAll(a.details())).append("\n  </ul>\n");
        }
        return sb.append("</div>").toString();
    }
}
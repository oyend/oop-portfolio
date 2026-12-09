package com.oyend.portfolio.render;

import com.oyend.portfolio.domain.Badge;

public class BadgeRenderer implements HtmlRenderer<Badge> {

    @Override
    public String render(Badge badge) {
        String cssClass = switch (badge.type()) {
            case ONGOING -> "progress";
            case AWARD -> "award";
            case MOCKUP -> "mockup";
        };
        return "<span class=\"badge " + cssClass + "\">" + Html.escape(badge.label()) + "</span>";
    }
}
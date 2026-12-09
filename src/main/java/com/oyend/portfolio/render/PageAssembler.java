package com.oyend.portfolio.render;

import com.oyend.portfolio.domain.Activity;
import com.oyend.portfolio.domain.PortfolioContent;
import com.oyend.portfolio.domain.Profile;
import com.oyend.portfolio.domain.Project;

import java.util.List;

public class PageAssembler {

    private static final List<String> PLACEHOLDERS =
            List.of("{{name}}", "{{header}}", "{{techStack}}", "{{activities}}", "{{projects}}");

    private final String template;
    private final HtmlRenderer<Profile> profileRenderer;
    private final HtmlRenderer<List<String>> techStackRenderer;
    private final HtmlRenderer<Activity> activityRenderer;
    private final HtmlRenderer<Project> projectRenderer;

    public PageAssembler(String template,
                         HtmlRenderer<Profile> profileRenderer,
                         HtmlRenderer<List<String>> techStackRenderer,
                         HtmlRenderer<Activity> activityRenderer,
                         HtmlRenderer<Project> projectRenderer) {
        for (String p : PLACEHOLDERS) {
            if (!template.contains(p))
                throw new IllegalArgumentException("템플릿에 자리표시자가 없습니다: " + p);
        }
        this.template = template;
        this.profileRenderer = profileRenderer;
        this.techStackRenderer = techStackRenderer;
        this.activityRenderer = activityRenderer;
        this.projectRenderer = projectRenderer;
    }

    public String assemble(PortfolioContent content) {
        return template
                .replace("{{name}}", Html.escape(content.profile().name()))
                .replace("{{header}}", profileRenderer.render(content.profile()))
                .replace("{{techStack}}", techStackRenderer.render(content.techStack()))
                .replace("{{activities}}", activityRenderer.renderAll(content.portfolio().activities()))
                .replace("{{projects}}", projectRenderer.renderAll(content.portfolio().projectsLatestFirst()));
    }
}
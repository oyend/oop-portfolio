package com.oyend.portfolio.loader;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oyend.portfolio.domain.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class PortfolioLoader {

    private final ObjectMapper mapper = new ObjectMapper();

    public PortfolioContent load(Path path) {
        try {
            return parse(Files.readString(path));
        } catch (IOException e) {
            throw new PortfolioLoadException(List.of("파일을 읽을 수 없습니다: " + path));
        }
    }

    /** 테스트에서 문자열로 바로 넣을 수 있도록 분리 */
    public PortfolioContent parse(String json) {
        JsonNode root;
        try {
            root = mapper.readTree(json);
        } catch (JsonProcessingException e) {
            throw new PortfolioLoadException(List.of("JSON 문법 오류: " + e.getOriginalMessage()));
        }

        List<String> errors = new ArrayList<>();
        requireArray(root, "projects", errors);
        requireArray(root, "activities", errors);

        Profile profile = collect(errors, "profile", () -> toProfile(root.path("profile")));
        List<String> techStack = strings(root.path("techStack"));
        List<Activity> activities = collectAll(errors, "activities", root.path("activities"), this::toActivity);
        List<Project> projects = collectAll(errors, "projects", root.path("projects"), this::toProject);

        // 항목 단위 오류가 있으면 여기서 멈춤 (불완전한 목록으로 Portfolio를 만들지 않음)
        if (!errors.isEmpty()) throw new PortfolioLoadException(errors);

        // 항목 간 규칙(제목 중복 등)은 Portfolio가 검사
        Portfolio portfolio = collect(errors, "projects", () -> new Portfolio(projects, activities));
        if (!errors.isEmpty()) throw new PortfolioLoadException(errors);

        return new PortfolioContent(profile, techStack, portfolio);
    }

    // ── 오류 수집 ──────────────────────────────────

    private <T> T collect(List<String> errors, String location, Supplier<T> creator) {
        try {
            return creator.get();
        } catch (InvalidPortfolioException e) {
            errors.add(location + ": " + e.getMessage());
            return null;
        }
    }

    private <T> List<T> collectAll(List<String> errors, String name, JsonNode array,
                                   Function<JsonNode, T> mapper) {
        List<T> result = new ArrayList<>();
        for (int i = 0; i < array.size(); i++) {
            JsonNode node = array.get(i);
            String title = text(node, "title");
            String location = name + "[" + i + "]" + (title == null ? "" : " " + title);
            T item = collect(errors, location, () -> mapper.apply(node));
            if (item != null) result.add(item);
        }
        return result;
    }

    private void requireArray(JsonNode root, String field, List<String> errors) {
        if (!root.path(field).isArray()) errors.add(field + ": 배열이 필요합니다");
    }

    // ── JSON → 도메인 변환 ──────────────────────────

    private Profile toProfile(JsonNode n) {
        String github = text(n, "github");
        return new Profile(text(n, "role"), text(n, "name"), strings(n.path("intro")),
                github == null ? null : new Link("GitHub", github));
    }

    private Activity toActivity(JsonNode n) {
        return new Activity(text(n, "title"), toPeriod(n.path("period")),
                text(n, "note"), toDetails(n.path("details")));
    }

    private Project toProject(JsonNode n) {
        return new Project(
                text(n, "title"),
                text(n, "event"),
                toPeriod(n.path("period")),
                toTeam(n.path("team")),
                text(n, "award"),
                ProjectKind.from(text(n, "kind")),
                text(n, "slogan"),
                text(n, "summary"),
                toDetails(n.path("details")),
                strings(n.path("tags")),
                toLinks(n.path("links")));
    }

    private Period toPeriod(JsonNode n) {
        return Period.parse(text(n, "start"), text(n, "end"));
    }

    private TeamComposition toTeam(JsonNode array) {
        List<TeamMember> members = new ArrayList<>();
        for (JsonNode m : array) {
            members.add(new TeamMember(text(m, "role"), m.path("count").asInt(0)));
        }
        return new TeamComposition(members);
    }

    private List<Detail> toDetails(JsonNode array) {
        List<Detail> details = new ArrayList<>();
        for (JsonNode d : array) {
            details.add(new Detail(text(d, "label"), text(d, "text"), strings(d.path("children"))));
        }
        return details;
    }

    private List<Link> toLinks(JsonNode array) {
        List<Link> links = new ArrayList<>();
        for (JsonNode l : array) {
            links.add(new Link(text(l, "label"), text(l, "url")));
        }
        return links;
    }

    // ── 값 꺼내기 ──────────────────────────────────

    /** 필드가 없거나 null이면 null */
    private static String text(JsonNode node, String field) {
        JsonNode v = node.get(field);
        return (v == null || v.isNull()) ? null : v.asText();
    }

    private static List<String> strings(JsonNode array) {
        List<String> list = new ArrayList<>();
        for (JsonNode s : array) list.add(s.asText());
        return list;
    }
}
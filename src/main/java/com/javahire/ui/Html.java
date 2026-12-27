package com.javahire.ui;

import java.util.*;

/**
 * Tiny, zero-dependency, XSS-safe Java 25 HTML5 component DSL.
 * All text content and attribute values are strictly HTML-escaped by default.
 */
public final class Html {

    private Html() {}

    public sealed interface Node permits Text, Raw, Tag, Fragment, Empty {
        void render(StringBuilder out);
    }

    public record Text(String value) implements Node {
        @Override
        public void render(StringBuilder out) {
            escape(value, out);
        }
    }

    public record Raw(String html) implements Node {
        @Override
        public void render(StringBuilder out) {
            if (html != null) out.append(html);
        }
    }

    public record Empty() implements Node {
        @Override
        public void render(StringBuilder out) {}
    }

    public record Fragment(List<Node> children) implements Node {
        @Override
        public void render(StringBuilder out) {
            for (Node n : children) {
                if (n != null) n.render(out);
            }
        }
    }

    private static final Set<String> VOID_TAGS = Set.of(
            "area", "base", "br", "col", "embed", "hr", "img", "input",
            "link", "meta", "param", "source", "track", "wbr"
    );

    public record Tag(String name, Map<String, String> attrs, List<Node> children) implements Node {
        @Override
        public void render(StringBuilder out) {
            out.append('<').append(name);
            for (var e : attrs.entrySet()) {
                String k = e.getKey();
                String v = e.getValue();
                if (v == null) continue;
                out.append(' ').append(k);
                if (!v.isEmpty() || !isBooleanAttr(k)) {
                    out.append("=\"");
                    escape(v, out);
                    out.append('"');
                }
            }
            out.append('>');
            if (VOID_TAGS.contains(name)) return;
            for (Node c : children) {
                if (c != null) c.render(out);
            }
            out.append("</").append(name).append('>');
        }
    }

    private static boolean isBooleanAttr(String k) {
        return switch (k) {
            case "required", "checked", "selected", "disabled", "readonly", "hidden", "open", "defer", "multiple", "novalidate" -> true;
            default -> false;
        };
    }

    public static void escape(String s, StringBuilder out) {
        if (s == null || s.isEmpty()) return;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&' -> out.append("&amp;");
                case '<' -> out.append("&lt;");
                case '>' -> out.append("&gt;");
                case '"' -> out.append("&quot;");
                case '\'' -> out.append("&#39;");
                default -> out.append(c);
            }
        }
    }

    public static String document(Node htmlNode) {
        StringBuilder sb = new StringBuilder(8192);
        sb.append("<!DOCTYPE html>");
        htmlNode.render(sb);
        return sb.toString();
    }

    public static String render(Node node) {
        StringBuilder sb = new StringBuilder(1024);
        node.render(sb);
        return sb.toString();
    }

    public static Node text(Object value) {
        return value == null ? empty() : new Text(value.toString());
    }

    public static Node raw(String html) {
        return new Raw(html);
    }

    public static Node empty() {
        return new Empty();
    }

    public static Node iff(boolean cond, Node node) {
        return cond ? node : empty();
    }

    public static Node fragment(Node... nodes) {
        return new Fragment(Arrays.asList(nodes));
    }

    public static Node fragment(List<Node> nodes) {
        return new Fragment(nodes);
    }

    public static Attrs attrs() {
        return new Attrs();
    }

    public static final class Attrs {
        private final LinkedHashMap<String, String> map = new LinkedHashMap<>();

        public Attrs id(String v) { return set("id", v); }
        public Attrs cls(String v) { return set("class", v); }
        public Attrs href(String v) { return set("href", safeUrl(v)); }
        public Attrs action(String v) { return set("action", safeUrl(v)); }
        public Attrs method(String v) { return set("method", v); }
        public Attrs type(String v) { return set("type", v); }
        public Attrs name(String v) { return set("name", v); }
        public Attrs value(Object v) { return v == null ? this : set("value", v.toString()); }
        public Attrs placeholder(String v) { return set("placeholder", v); }
        public Attrs forId(String v) { return set("for", v); }
        public Attrs style(String v) { return set("style", v); }
        public Attrs target(String v) { return set("target", v); }
        public Attrs rel(String v) { return set("rel", v); }
        public Attrs role(String v) { return set("role", v); }
        public Attrs accept(String v) { return set("accept", v); }
        public Attrs enctype(String v) { return set("enctype", v); }
        public Attrs autocomplete(String v) { return set("autocomplete", v); }
        public Attrs rows(int r) { return set("rows", Integer.toString(r)); }
        public Attrs min(String v) { return set("min", v); }
        public Attrs step(String v) { return set("step", v); }
        public Attrs maxlength(int m) { return set("maxlength", Integer.toString(m)); }
        public Attrs minlength(int m) { return set("minlength", Integer.toString(m)); }
        public Attrs ariaLabel(String v) { return set("aria-label", v); }
        public Attrs ariaHidden() { return set("aria-hidden", "true"); }
        public Attrs required() { return set("required", ""); }
        public Attrs required(boolean b) { return b ? required() : this; }
        public Attrs checked(boolean b) { return b ? set("checked", "") : this; }
        public Attrs selected(boolean b) { return b ? set("selected", "") : this; }
        public Attrs open() { return set("open", ""); }
        public Attrs set(String k, String v) {
            if (k != null && v != null) map.put(k, v);
            return this;
        }
        Map<String, String> build() { return map; }
    }

    private static String safeUrl(String url) {
        if (url == null) return "";
        String t = url.trim();
        String lower = t.toLowerCase(Locale.ROOT);
        if (lower.startsWith("javascript:") || lower.startsWith("data:") || lower.startsWith("vbscript:")) {
            return "#";
        }
        return t;
    }

    public static Tag tag(String name, Attrs attrs, Node... children) {
        return new Tag(name, attrs == null ? Map.of() : attrs.build(), Arrays.asList(children));
    }

    public static Tag tag(String name, Attrs attrs, List<Node> children) {
        return new Tag(name, attrs == null ? Map.of() : attrs.build(), children);
    }

    public static Tag tag(String name, Node... children) {
        return new Tag(name, Map.of(), Arrays.asList(children));
    }

    public static Tag html(Attrs a, Node... c) { return tag("html", a, c); }
    public static Tag head(Node... c) { return tag("head", c); }
    public static Tag body(Node... c) { return tag("body", c); }
    public static Tag meta(Attrs a) { return tag("meta", a); }
    public static Tag link(Attrs a) { return tag("link", a); }
    public static Tag title(String t) { return tag("title", text(t)); }

    public static Tag header(Attrs a, Node... c) { return tag("header", a, c); }
    public static Tag nav(Attrs a, Node... c) { return tag("nav", a, c); }
    public static Tag main(Attrs a, Node... c) { return tag("main", a, c); }
    public static Tag main(Node... c) { return tag("main", c); }
    public static Tag section(Attrs a, Node... c) { return tag("section", a, c); }
    public static Tag article(Attrs a, Node... c) { return tag("article", a, c); }
    public static Tag aside(Attrs a, Node... c) { return tag("aside", a, c); }
    public static Tag footer(Attrs a, Node... c) { return tag("footer", a, c); }
    public static Tag details(Attrs a, Node... c) { return tag("details", a, c); }
    public static Tag summary(Attrs a, Node... c) { return tag("summary", a, c); }

    public static Tag div(Attrs a, Node... c) { return tag("div", a, c); }
    public static Tag div(Attrs a, List<Node> c) { return tag("div", a, c); }
    public static Tag div(Node... c) { return tag("div", c); }
    public static Tag span(Attrs a, Node... c) { return tag("span", a, c); }
    public static Tag span(Attrs a, String t) { return tag("span", a, text(t)); }
    public static Tag span(Node... c) { return tag("span", null, c); }
    public static Tag span(String t) { return tag("span", text(t)); }
    public static Tag strong(String t) { return tag("strong", text(t)); }
    public static Tag p(Attrs a, Node... c) { return tag("p", a, c); }
    public static Tag p(Attrs a, String t) { return tag("p", a, text(t)); }
    public static Tag p(String t) { return tag("p", text(t)); }
    public static Tag h1(Attrs a, Node... c) { return tag("h1", a, c); }
    public static Tag h1(Attrs a, String t) { return tag("h1", a, text(t)); }
    public static Tag h1(String t) { return tag("h1", text(t)); }
    public static Tag h2(Attrs a, Node... c) { return tag("h2", a, c); }
    public static Tag h2(Attrs a, String t) { return tag("h2", a, text(t)); }
    public static Tag h2(String t) { return tag("h2", text(t)); }
    public static Tag h3(Attrs a, String t) { return tag("h3", a, text(t)); }
    public static Tag h3(String t) { return tag("h3", text(t)); }
    public static Tag a(Attrs a, Node... c) { return tag("a", a, c); }
    public static Tag a(Attrs a, String t) { return tag("a", a, text(t)); }
    public static Tag ul(Attrs a, List<Node> c) { return tag("ul", a, c); }
    public static Tag li(Node... c) { return tag("li", c); }

    public static Tag form(Attrs a, Node... c) { return tag("form", a, c); }
    public static Tag label(Attrs a, Node... c) { return tag("label", a, c); }
    public static Tag label(Attrs a, String t) { return tag("label", a, text(t)); }
    public static Tag input(Attrs a) { return tag("input", a); }
    public static Tag select(Attrs a, List<Node> c) { return tag("select", a, c); }
    public static Tag select(Attrs a, Node... c) { return tag("select", a, c); }
    public static Tag option(Attrs a, String t) { return tag("option", a, text(t)); }
    public static Tag textarea(Attrs a, String val) { return tag("textarea", a, text(val == null ? "" : val)); }
    public static Tag button(Attrs a, String t) { return tag("button", a, text(t)); }
    public static Tag button(Attrs a, Node... c) { return tag("button", a, c); }

    public static Tag table(Node... c) { return tag("table", c); }
    public static Tag thead(Node... c) { return tag("thead", c); }
    public static Tag tbody(List<Node> c) { return tag("tbody", null, c); }
    public static Tag tr(Node... c) { return tag("tr", c); }
    public static Tag th(String t) { return tag("th", text(t)); }
    public static Tag td(Attrs a, Node... c) { return tag("td", a, c); }
    public static Tag td(Node... c) { return tag("td", c); }
    public static Tag td(String t) { return tag("td", text(t)); }
    public static Tag br() { return tag("br"); }
}

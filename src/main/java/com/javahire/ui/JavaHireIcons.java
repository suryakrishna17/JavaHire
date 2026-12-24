package com.javahire.ui;

import com.javahire.ui.Html.Node;

/**
 * Minimal stroke-based SVG icon set and brand mark served straight from pure Java.
 */
public final class JavaHireIcons {

    private JavaHireIcons() {}

    public static final String FAVICON_SVG = """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 32 32" fill="none">
              <rect width="32" height="32" rx="7" fill="#111111"/>
              <text x="16" y="21" text-anchor="middle" fill="#FAF9F6" font-family="ui-sans-serif,system-ui,sans-serif" font-weight="800" font-size="13" letter-spacing="-0.5">JH</text>
              <circle cx="25" cy="7" r="3" fill="#14B8A6"/>
            </svg>
            """;

    public static Node brandMark() {
        return Html.raw("<span class=\"brand-mark\" aria-hidden=\"true\">JH<span class=\"brand-dot\"></span></span>");
    }

    public static Node menu() {
        return Html.raw("<svg class=\"icon\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"M4 7h16M4 17h16\"/></svg>");
    }

    public static Node search() {
        return Html.raw("<svg class=\"icon\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><circle cx=\"11\" cy=\"11\" r=\"7\"/><path d=\"m20 20-3.5-3.5\"/></svg>");
    }

    public static Node pin() {
        return Html.raw("<svg class=\"icon icon-sm\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"M12 21s7-5.6 7-11a7 7 0 1 0-14 0c0 5.4 7 11 7 11Z\"/><circle cx=\"12\" cy=\"10\" r=\"2.4\"/></svg>");
    }

    public static Node arrowRight() {
        return Html.raw("<svg class=\"icon icon-sm\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"M5 12h14m-5-5 5 5-5 5\"/></svg>");
    }

    public static Node arrowUpRight() {
        return Html.raw("<svg class=\"icon icon-sm\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"M7 17 17 7M9 7h8v8\"/></svg>");
    }

    public static Node chevronLeft() {
        return Html.raw("<svg class=\"icon icon-sm\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"m15 18-6-6 6-6\"/></svg>");
    }

    public static Node check() {
        return Html.raw("<svg class=\"icon icon-sm\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"m5 12 4.5 4.5L19 7\"/></svg>");
    }

    public static Node shield() {
        return Html.raw("<svg class=\"icon\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"M12 3 4 6v6c0 5 3.4 8.2 8 9 4.6-.8 8-4 8-9V6l-8-3Z\"/><path d=\"m9 12 2 2 4-4\"/></svg>");
    }

    public static Node cpu() {
        return Html.raw("<svg class=\"icon\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><rect x=\"7\" y=\"7\" width=\"10\" height=\"10\" rx=\"2\"/><path d=\"M9 2v3m6-3v3M9 19v3m6-3v3M2 9h3m-3 6h3m14-6h3m-3 6h3\"/></svg>");
    }

    public static Node globe() {
        return Html.raw("<svg class=\"icon\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><circle cx=\"12\" cy=\"12\" r=\"9\"/><path d=\"M3 12h18M12 3a14 14 0 0 1 0 18M12 3a14 14 0 0 0 0 18\"/></svg>");
    }
}

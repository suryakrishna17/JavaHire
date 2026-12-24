package com.javahire.ui;

import com.javahire.ui.Html.Node;

/**
 * Pure Java SVG icon constants and favicon resource — replaces standalone .svg asset files.
 */
public final class JavaHireIcons {

    private JavaHireIcons() {}

    public static final String FAVICON_SVG = """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 32 32" fill="none">
              <rect width="32" height="32" rx="8" fill="#0369A1"/>
              <path d="M10 12h12v10a2 2 0 0 1-2 2H12a2 2 0 0 1-2-2V12Z" stroke="#fff" stroke-width="2"/>
              <path d="M13 12v-1a3 3 0 0 1 6 0v1" stroke="#fff" stroke-width="2" stroke-linecap="round"/>
              <circle cx="16" cy="18" r="1.5" fill="#22C55E"/>
            </svg>
            """;

    public static Node briefcase() {
        return Html.raw("<svg class=\"icon\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><rect x=\"3\" y=\"7\" width=\"18\" height=\"13\" rx=\"2\"/><path d=\"M8 7V5a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2\"/><path d=\"M3 13h18\"/></svg>");
    }

    public static Node menu() {
        return Html.raw("<svg class=\"icon\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"M4 6h16M4 12h16M4 18h16\"/></svg>");
    }

    public static Node layersSmall() {
        return Html.raw("<svg class=\"icon icon-sm\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"M12 2 2 7l10 5 10-5-10-5Z\"/><path d=\"m2 17 10 5 10-5M2 12l10 5 10-5\"/></svg>");
    }

    public static Node search() {
        return Html.raw("<svg class=\"icon\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><circle cx=\"11\" cy=\"11\" r=\"8\"/><path d=\"m21 21-4.3-4.3\"/></svg>");
    }

    public static Node pin() {
        return Html.raw("<svg class=\"icon\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z\"/><circle cx=\"12\" cy=\"10\" r=\"3\"/></svg>");
    }

    public static Node pinSmall() {
        return Html.raw("<svg class=\"icon icon-sm\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z\"/><circle cx=\"12\" cy=\"10\" r=\"3\"/></svg>");
    }

    public static Node chevronRight() {
        return Html.raw("<svg class=\"icon icon-sm\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"m9 18 6-6-6-6\"/></svg>");
    }

    public static Node chevronLeft() {
        return Html.raw("<svg class=\"icon icon-sm\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"m15 18-6-6 6-6\"/></svg>");
    }
}

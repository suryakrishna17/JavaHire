package com.javahire.ui;

import org.junit.jupiter.api.Test;
import org.springframework.security.web.csrf.DefaultCsrfToken;

import static org.junit.jupiter.api.Assertions.*;

class PureJavaViewTest {

    @Test
    void htmlDslEscapesTextAndAttributesAgainstXss() {
        String rendered = Html.render(Html.div(
                Html.attrs().set("title", "\" onclick=\"alert(1)"),
                Html.text("<script>alert('xss')</script>")
        ));
        assertFalse(rendered.contains("<script>"));
        assertTrue(rendered.contains("&lt;script&gt;alert(&#39;xss&#39;)&lt;/script&gt;"));
        assertTrue(rendered.contains("&quot; onclick=&quot;alert(1)"));
    }

    @Test
    void htmlDslBlocksJavascriptUrls() {
        String link = Html.render(Html.a(Html.attrs().href("javascript:alert(1)"), "click"));
        assertTrue(link.contains("href=\"#\""));
        assertFalse(link.contains("javascript:"));
    }

    @Test
    void loginViewIncludesCsrfAndDemoButtonsWhenSeeded() {
        var csrf = new DefaultCsrfToken("X-CSRF-TOKEN", "_csrf", "tok-123");
        var ctx = new LayoutView.PageContext("Sign In", null, csrf, null, null);
        String html = AuthView.login(ctx, false, false, true);
        assertTrue(html.startsWith("<!DOCTYPE html>"));
        assertTrue(html.contains("name=\"_csrf\" value=\"tok-123\""));
        assertTrue(html.contains("alex.dev@javahire.dev"));
        assertFalse(html.contains("<script"));
    }

    @Test
    void themeAndFaviconServedFromPureJava() {
        assertTrue(JavaHireTheme.CSS.contains("--ink: #111111"));
        assertTrue(JavaHireTheme.CSS.contains("--bg: #FAF9F6"));
        assertTrue(JavaHireTheme.CSS.contains("RECRUITER"));
        assertTrue(JavaHireTheme.CSS.contains("view-timeline-name: --cyl-scroll"));
        assertTrue(JavaHireTheme.CSS.contains("transform-style: preserve-3d"));
        assertTrue(JavaHireIcons.FAVICON_SVG.contains("<svg"));
    }
}

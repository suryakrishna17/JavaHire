package com.javahire.ui;

import com.javahire.domain.Job;
import com.javahire.ui.Html.Node;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static com.javahire.ui.Html.*;

/**
 * Shared page shell, navbar, CSRF helper, flash banners, footer, and reusable UI components.
 */
public final class LayoutView {

    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMM d, yyyy").withZone(ZoneOffset.UTC);
    public static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm").withZone(ZoneOffset.UTC);
    public static final DateTimeFormatter AUDIT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneOffset.UTC);

    private LayoutView() {}

    public record PageContext(
            String title,
            Authentication auth,
            CsrfToken csrf,
            String success,
            String error
    ) {
        public boolean authenticated() {
            return auth != null && auth.isAuthenticated()
                    && !"anonymousUser".equals(auth.getPrincipal());
        }

        public boolean hasRole(String role) {
            if (!authenticated()) return false;
            String authority = "ROLE_" + role;
            return auth.getAuthorities().stream().anyMatch(a -> authority.equals(a.getAuthority()));
        }
    }

    public static String page(PageContext ctx, Node content) {
        List<Node> headNodes = List.of(
                meta(attrs().set("charset", "UTF-8")),
                meta(attrs().name("viewport").set("content", "width=device-width, initial-scale=1.0")),
                title(ctx.title() + " · JavaHire"),
                link(attrs().rel("icon").type("image/svg+xml").href("/favicon.svg")),
                link(attrs().rel("preconnect").href("https://fonts.googleapis.com")),
                link(attrs().rel("preconnect").href("https://fonts.gstatic.com").set("crossorigin", "")),
                link(attrs().href("https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@500;600&family=Plus+Jakarta+Sans:wght@700;800&display=swap").rel("stylesheet")),
                link(attrs().rel("stylesheet").href("/css/app.css"))
        );

        return document(html(attrs().set("lang", "en"),
                tag("head", null, headNodes),
                body(
                        navbar(ctx),
                        flash(ctx),
                        content,
                        footer()
                )
        ));
    }

    public static Node csrfInput(CsrfToken csrf) {
        if (csrf == null) return empty();
        return input(attrs().type("hidden").name(csrf.getParameterName()).value(csrf.getToken()));
    }

    public static String fmtDate(Instant instant) {
        return instant == null ? "—" : DATE_FMT.format(instant);
    }

    public static String fmtDateTime(Instant instant) {
        return instant == null ? "—" : DATETIME_FMT.format(instant);
    }

    public static String fmtAudit(Instant instant) {
        return instant == null ? "—" : AUDIT_FMT.format(instant);
    }

    public static String enc(String val) {
        return val == null ? "" : URLEncoder.encode(val, StandardCharsets.UTF_8);
    }

    private static Node navbar(PageContext ctx) {
        List<Node> links = new ArrayList<>();
        links.add(a(attrs().cls("nav-link").href("/jobs"), "Browse Jobs"));
        links.add(a(attrs().cls("nav-link").href("/swagger-ui.html").target("_blank").rel("noopener"), "REST API Docs"));
        if (ctx.hasRole("SEEKER")) {
            links.add(a(attrs().cls("nav-link").href("/seeker/dashboard"), "My Applications"));
            links.add(a(attrs().cls("nav-link").href("/seeker/saved"), "Saved"));
        }
        if (ctx.hasRole("RECRUITER")) {
            links.add(a(attrs().cls("nav-link").href("/recruiter/dashboard"), "Recruiter Hub"));
        }
        if (ctx.hasRole("ADMIN")) {
            links.add(a(attrs().cls("nav-link").href("/admin/dashboard"), "Admin Console"));
        }

        List<Node> actions = new ArrayList<>();
        if (!ctx.authenticated()) {
            actions.add(a(attrs().cls("btn btn-ghost").href("/login"), "Sign in"));
            actions.add(a(attrs().cls("btn btn-primary").href("/register"), "Get Started"));
        } else {
            actions.add(a(attrs().cls("btn btn-outline btn-sm").href("/dashboard"), "Dashboard"));
            actions.add(form(attrs().cls("inline-form").action("/logout").method("post"),
                    csrfInput(ctx.csrf()),
                    button(attrs().cls("btn btn-ghost btn-sm").type("submit"), "Sign out")
            ));
        }

        List<Node> mobileItems = new ArrayList<>(links);
        mobileItems.addAll(actions);

        return header(attrs().cls("site-header"),
                div(attrs().cls("container nav-inner"),
                        a(attrs().cls("brand").href("/"),
                                span(attrs().cls("brand-mark").ariaHidden(), JavaHireIcons.briefcase()),
                                span("JavaHire")
                        ),
                        nav(attrs().cls("nav-links").ariaLabel("Primary"), links.toArray(Node[]::new)),
                        div(attrs().cls("nav-actions"), actions.toArray(Node[]::new)),
                        details(attrs().cls("mobile-nav"),
                                summary(attrs().ariaLabel("Toggle navigation"), JavaHireIcons.menu()),
                                div(attrs().cls("mobile-nav-panel"), mobileItems.toArray(Node[]::new))
                        )
                )
        );
    }

    private static Node flash(PageContext ctx) {
        if ((ctx.success() == null || ctx.success().isBlank())
                && (ctx.error() == null || ctx.error().isBlank())) {
            return empty();
        }
        return div(attrs().cls("flash-stack"),
                iff(ctx.success() != null && !ctx.success().isBlank(),
                        div(attrs().cls("alert alert-success").role("status"), span(ctx.success()))),
                iff(ctx.error() != null && !ctx.error().isBlank(),
                        div(attrs().cls("alert alert-error").role("alert"), span(ctx.error())))
        );
    }

    private static Node footer() {
        return Html.footer(attrs().cls("site-footer"),
                div(attrs().cls("container"),
                        div(attrs().cls("footer-grid"),
                                div(
                                        a(attrs().cls("brand").href("/"),
                                                span(attrs().cls("brand-mark").ariaHidden(), JavaHireIcons.briefcase()),
                                                span("JavaHire")
                                        ),
                                        p(attrs().cls("small muted").style("margin-top:10px; max-width:300px;"),
                                                "Production-grade hiring marketplace running 100% in Java — pure Java HTML DSL, Spring Boot 4, Virtual Threads, Flyway, and PostgreSQL.")
                                ),
                                div(
                                        div(attrs().cls("footer-title"), text("Candidates")),
                                        ul(attrs().cls("footer-list"), List.of(
                                                li(a(attrs().href("/jobs"), "Browse All Roles")),
                                                li(a(attrs().href("/jobs?workMode=REMOTE"), "Remote Jobs")),
                                                li(a(attrs().href("/register"), "Create Seeker Profile"))
                                        ))
                                ),
                                div(
                                        div(attrs().cls("footer-title"), text("Employers")),
                                        ul(attrs().cls("footer-list"), List.of(
                                                li(a(attrs().href("/recruiter/jobs/new"), "Post a Job")),
                                                li(a(attrs().href("/recruiter/dashboard"), "Manage Applicants")),
                                                li(a(attrs().href("/register"), "Recruiter Signup"))
                                        ))
                                ),
                                div(
                                        div(attrs().cls("footer-title"), text("Platform & API")),
                                        ul(attrs().cls("footer-list"), List.of(
                                                li(a(attrs().href("/swagger-ui.html").target("_blank").rel("noopener"), "OpenAPI / Swagger UI")),
                                                li(a(attrs().href("/v3/api-docs").target("_blank").rel("noopener"), "OpenAPI JSON Spec")),
                                                li(a(attrs().href("/actuator/health").target("_blank").rel("noopener"), "Health Probe"))
                                        ))
                                )
                        ),
                        div(attrs().cls("footer-bottom"),
                                span("© 2026 JavaHire. Pure Java codebase — zero templates, zero JavaScript."),
                                span(attrs().cls("mono small"), "Java 25 LTS · Spring Boot 4 · Virtual Threads")
                        )
                )
        );
    }

    public static Node jobCard(Job job, boolean showFeaturedTag, boolean isSaved, String actionLabel) {
        List<Node> skillTags = job.getSkillList().stream().limit(4)
                .map(s -> (Node) span(attrs().cls("tag"), s))
                .toList();
        Node badgeNode = job.isExternal()
                ? span(attrs().cls("badge badge-submitted").style("margin-left:4px; padding:1px 7px;"), "Live · " + job.getExternalSourceLabel())
                : iff(job.getCompany().isVerified(),
                        span(attrs().cls("badge badge-verified").style("margin-left:4px; padding:1px 7px;"), "Verified"));

        return article(attrs().cls("card card-interactive job-card"),
                div(attrs().cls("job-card-top"),
                        div(attrs().cls("company-row"),
                                div(attrs().cls("company-avatar"), text(job.getDisplayCompanyInitials())),
                                div(
                                        div(attrs().cls("small muted"),
                                                span(job.getDisplayCompanyName()),
                                                badgeNode
                                        ),
                                        a(attrs().cls("job-title-link").href("/jobs/" + job.getId()), job.getTitle())
                                )
                        ),
                        iff(showFeaturedTag && job.isFeatured(), span(attrs().cls("tag tag-featured"), "Featured"))
                ),
                div(attrs().cls("job-meta"),
                        span(JavaHireIcons.pinSmall(), text(job.getLocation())),
                        span(job.getWorkMode().getLabel()),
                        span(job.getEmploymentType().getLabel())
                ),
                p(attrs().cls("small").style("margin:0;"), job.getSummary()),
                div(attrs().cls("tag-row"), skillTags),
                div(attrs().cls("job-card-footer"),
                        span(attrs().cls("salary"), job.getSalaryDisplay()),
                        div(attrs().cls("actions-row"),
                                iff(isSaved, span(attrs().cls("badge badge-submitted"), "Saved")),
                                a(attrs().cls("btn btn-outline btn-sm").href("/jobs/" + job.getId()), actionLabel)
                        )
                )
        );
    }

    public static Node statusBadge(String enumName, String label) {
        return span(attrs().cls("badge badge-" + enumName.toLowerCase(Locale.ROOT)), label);
    }

    public static Node kpiCard(String label, Object value, String sub) {
        return div(attrs().cls("kpi-card"),
                div(attrs().cls("kpi-label"), text(label)),
                div(attrs().cls("kpi-value"), text(value)),
                iff(sub != null && !sub.isBlank(), div(attrs().cls("kpi-sub"), text(sub)))
        );
    }
}

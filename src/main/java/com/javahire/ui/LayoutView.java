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
 * Shared Swiss-Editorial shell, top hairline navbar, deterministic monograms,
 * Ashby/Linear job rows & cards, CSRF inputs, flash banners, and footer.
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
                link(attrs().href("https://fonts.googleapis.com/css2?family=Instrument+Serif:ital@0;1&family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@500;600;700&display=swap").rel("stylesheet")),
                link(attrs().rel("stylesheet").href("/css/app.css?v=" + Integer.toHexString(JavaHireTheme.CSS.hashCode())))
        );

        return document(html(attrs().set("lang", "en"),
                tag("head", null, headNodes),
                body(navbar(ctx), flash(ctx), content, pageFooter())
        ));
    }

    public static Node csrfInput(CsrfToken csrf) {
        if (csrf == null) return empty();
        return input(attrs().type("hidden").name(csrf.getParameterName()).value(csrf.getToken()));
    }

    public static String fmtDate(Instant instant) { return instant == null ? "—" : DATE_FMT.format(instant); }
    public static String fmtDateTime(Instant instant) { return instant == null ? "—" : DATETIME_FMT.format(instant); }
    public static String fmtAudit(Instant instant) { return instant == null ? "—" : AUDIT_FMT.format(instant); }
    public static String enc(String val) { return val == null ? "" : URLEncoder.encode(val, StandardCharsets.UTF_8); }

    public static Node monogram(String companyName, String initials, String sizeCls) {
        int bucket = Math.floorMod(companyName == null ? 0 : companyName.hashCode(), 8);
        String cls = "monogram mg-" + bucket + (sizeCls == null || sizeCls.isEmpty() ? "" : " " + sizeCls);
        return div(attrs().cls(cls).ariaHidden(), text(initials));
    }

    private static Node navbar(PageContext ctx) {
        List<Node> links = new ArrayList<>();
        links.add(a(attrs().cls("nav-link").href("/jobs"), "Jobs"));
        links.add(a(attrs().cls("nav-link").href("/swagger-ui.html").target("_blank").rel("noopener"), "API"));
        if (ctx.hasRole("SEEKER")) {
            links.add(a(attrs().cls("nav-link").href("/seeker/dashboard"), "Applications"));
            links.add(a(attrs().cls("nav-link").href("/seeker/saved"), "Saved"));
        }
        if (ctx.hasRole("RECRUITER")) {
            links.add(a(attrs().cls("nav-link").href("/recruiter/dashboard"), "Recruiter"));
        }
        if (ctx.hasRole("ADMIN")) {
            links.add(a(attrs().cls("nav-link").href("/admin/dashboard"), "Admin"));
        }

        List<Node> actions = new ArrayList<>();
        if (!ctx.authenticated()) {
            actions.add(a(attrs().cls("btn btn-ghost btn-sm").href("/login"), "Sign in"));
            actions.add(a(attrs().cls("btn btn-ink btn-sm").href("/recruiter/jobs/new"), "Post a job"));
        } else {
            actions.add(a(attrs().cls("btn btn-outline btn-sm").href("/dashboard"), "Dashboard"));
            actions.add(form(attrs().cls("inline-form").action("/logout").method("post"),
                    csrfInput(ctx.csrf()),
                    button(attrs().cls("btn btn-ghost btn-sm").type("submit"), "Sign out")));
        }

        List<Node> mobileItems = new ArrayList<>(links);
        mobileItems.addAll(actions);

        return header(attrs().cls("site-header"),
                div(attrs().cls("container nav-inner"),
                        div(attrs().cls("brand-cluster"),
                                a(attrs().cls("brand").href("/"), JavaHireIcons.brandMark(), span("JavaHire")),
                                span(attrs().cls("nav-live-pill"), raw("<span class=\"live-dot\"></span>"), text("Java 25 · Live"))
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
                        div(attrs().cls("alert alert-success").role("status"), JavaHireIcons.check(), span(ctx.success()))),
                iff(ctx.error() != null && !ctx.error().isBlank(),
                        div(attrs().cls("alert alert-error").role("alert"), span(ctx.error())))
        );
    }

    private static Node pageFooter() {
        return Html.footer(attrs().cls("site-footer"),
                div(attrs().cls("container"),
                        div(attrs().cls("footer-grid"),
                                div(
                                        a(attrs().cls("brand").href("/"), JavaHireIcons.brandMark(), span("JavaHire")),
                                        p(attrs().cls("small muted").style("margin-top:10px; max-width:290px;"),
                                                "A hiring directory across every craft, engineered end-to-end in pure Java 25 — zero templates, zero JS runtime.")
                                ),
                                div(
                                        div(attrs().cls("footer-title"), text("Candidates")),
                                        ul(attrs().cls("footer-list"), List.of(
                                                li(a(attrs().href("/jobs"), "All Open Roles")),
                                                li(a(attrs().href("/jobs?workMode=REMOTE"), "Remote Roles")),
                                                li(a(attrs().href("/jobs?source=direct"), "Direct Employers")),
                                                li(a(attrs().href("/register"), "Create Profile"))
                                        ))
                                ),
                                div(
                                        div(attrs().cls("footer-title"), text("Employers")),
                                        ul(attrs().cls("footer-list"), List.of(
                                                li(a(attrs().href("/recruiter/jobs/new"), "Post a Role")),
                                                li(a(attrs().href("/recruiter/dashboard"), "Applicant Pipeline")),
                                                li(a(attrs().href("/register"), "Recruiter Signup"))
                                        ))
                                ),
                                div(
                                        div(attrs().cls("footer-title"), text("Engineering")),
                                        ul(attrs().cls("footer-list"), List.of(
                                                li(a(attrs().href("/swagger-ui.html").target("_blank").rel("noopener"), "OpenAPI 3.1 Docs")),
                                                li(a(attrs().href("/v3/api-docs").target("_blank").rel("noopener"), "OpenAPI JSON")),
                                                li(a(attrs().href("/actuator/health").target("_blank").rel("noopener"), "Health Probe"))
                                        ))
                                )
                        ),
                        div(attrs().cls("footer-bottom"),
                                span("© 2026 JavaHire · Engineered in pure Java 25"),
                                span(attrs().cls("mono xs"), "Spring Boot 4 · Virtual Threads · Neon Postgres")
                        )
                )
        );
    }

    /** High-density Ashby/Linear-inspired ledger row for /jobs. */
    public static Node jobRow(Job job, boolean isSaved) {
        Node originBadge = job.isExternal()
                ? span(attrs().cls("badge badge-external"), job.getExternalSourceLabel())
                : iff(job.getCompany().isVerified(), span(attrs().cls("badge badge-verified"), "Direct"));

        List<Node> skills = job.getSkillList().stream().limit(4)
                .map(s -> (Node) span(attrs().cls("tag"), s))
                .toList();

        return article(attrs().cls("job-row"),
                monogram(job.getDisplayCompanyName(), job.getDisplayCompanyInitials(), ""),
                div(
                        a(attrs().cls("job-row-title").href("/jobs/" + job.getId()), job.getTitle()),
                        div(attrs().cls("job-row-sub"),
                                span(job.getDisplayCompanyName()),
                                span(attrs().cls("faint"), "·"),
                                span(job.getCategory()),
                                originBadge,
                                iff(job.isFeatured(), span(attrs().cls("badge badge-featured"), "Featured")),
                                iff(isSaved, span(attrs().cls("badge badge-submitted"), "Saved"))
                        ),
                        div(attrs().cls("job-row-tags"), skills)
                ),
                div(attrs().cls("job-row-meta"),
                        span(JavaHireIcons.pin(), text(job.getLocation())),
                        span(attrs().cls("muted xs"), text(job.getWorkMode().getLabel() + " · " + job.getEmploymentType().getLabel() + " · " + job.getExperienceLevel().getLabel()))
                ),
                div(attrs().cls("job-row-right"),
                        span(attrs().cls("salary"), job.getSalaryDisplay()),
                        a(attrs().cls("btn btn-outline btn-sm").href("/jobs/" + job.getId()),
                                text(job.isExternal() ? "Open" : "Apply"),
                                job.isExternal() ? JavaHireIcons.arrowUpRight() : JavaHireIcons.arrowRight())
                )
        );
    }

    /** Compact editorial card for homepage featured grid. */
    public static Node jobCard(Job job, boolean showFeaturedTag, boolean isSaved, String actionLabel) {
        Node badgeNode = job.isExternal()
                ? span(attrs().cls("badge badge-external"), job.getExternalSourceLabel())
                : iff(job.getCompany().isVerified(), span(attrs().cls("badge badge-verified"), "Direct"));

        List<Node> skillTags = job.getSkillList().stream().limit(3)
                .map(s -> (Node) span(attrs().cls("tag"), s))
                .toList();

        return article(attrs().cls("job-card"),
                div(attrs().cls("job-card-head"),
                        div(attrs().cls("company-row"),
                                monogram(job.getDisplayCompanyName(), job.getDisplayCompanyInitials(), "monogram-sm"),
                                div(
                                        div(attrs().cls("xs muted"), text(job.getDisplayCompanyName())),
                                        div(attrs().cls("xs faint"), text(job.getCategory()))
                                )
                        ),
                        badgeNode
                ),
                a(attrs().cls("job-title-link").href("/jobs/" + job.getId()), job.getTitle()),
                div(attrs().cls("job-meta"),
                        span(JavaHireIcons.pin(), text(job.getLocation())),
                        span(job.getWorkMode().getLabel())
                ),
                div(attrs().cls("tag-row"), skillTags),
                div(attrs().cls("job-card-footer"),
                        span(attrs().cls("salary"), job.getSalaryDisplay()),
                        a(attrs().cls("small").style("font-weight:600; display:inline-flex; align-items:center; gap:3px;").href("/jobs/" + job.getId()),
                                text(actionLabel), JavaHireIcons.arrowRight())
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

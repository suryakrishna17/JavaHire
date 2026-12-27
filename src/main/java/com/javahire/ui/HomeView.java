package com.javahire.ui;

import com.javahire.domain.Job;
import com.javahire.dto.PortalDtos.NamedCount;
import com.javahire.dto.PortalDtos.PortalStats;
import com.javahire.ui.Html.Node;
import com.javahire.ui.LayoutView.PageContext;

import java.util.List;

import static com.javahire.ui.Html.*;
import static com.javahire.ui.LayoutView.*;

public final class HomeView {

    private HomeView() {}

    public static String render(PageContext ctx, List<Job> featuredJobs, List<Job> showcaseJobs,
                                PortalStats stats, List<String> categories) {
        List<Node> livePreviewRows = featuredJobs.stream().limit(4).map(j -> (Node) a(
                attrs().cls("sheet-row").href("/jobs/" + j.getId()),
                monogram(j.getDisplayCompanyName(), j.getDisplayCompanyInitials(), "monogram-sm"),
                div(
                        div(attrs().style("font-weight:600; font-size:0.89rem; color:var(--ink); line-height:1.25;"), text(j.getTitle())),
                        div(attrs().cls("xs muted").style("margin-top:2px;"),
                                text(j.getDisplayCompanyName() + " · " + j.getWorkMode().getLabel()))
                ),
                div(attrs().style("text-align:right;"),
                        div(attrs().cls("mono xs").style("font-weight:600; color:var(--ink);"), text(j.getSalaryDisplay())),
                        div(attrs().cls("xs faint"), text(j.isExternal() ? j.getExternalSourceLabel() : "Direct"))
                )
        )).toList();

        List<Node> catPills = stats.jobsByCategory().isEmpty()
                ? categories.stream().map(cat -> (Node) a(attrs().cls("cat-pill").href("/jobs?category=" + enc(cat)), text(cat))).toList()
                : stats.jobsByCategory().stream().map(nc -> catPill(nc)).toList();

        Node body = main(
                // Asymmetric Editorial Hero + Live Desk Ledger
                section(attrs().cls("hero"),
                        div(attrs().cls("container hero-grid"),
                                div(
                                        div(attrs().cls("hero-kicker"),
                                                raw("<span class=\"live-dot\"></span>"),
                                                text("Every field · 100% Pure Java 25")),
                                        h1(attrs(),
                                                text("Work worth doing, across "),
                                                span(attrs().cls("serif-accent"), "every craft.")),
                                        p(attrs().cls("hero-sub"),
                                                "Direct employer openings and live roles synced every 6 hours from Remotive, Jobicy, and Arbeitnow — rendered straight from a pure Java codebase with zero templates and zero JS."),
                                        form(attrs().cls("hero-search").action("/jobs").method("get").role("search"),
                                                label(attrs().cls("search-field"),
                                                        JavaHireIcons.search(),
                                                        input(attrs().type("text").name("q")
                                                                .placeholder("Title, skill, or company...")
                                                                .ariaLabel("Job title, skill, or company"))),
                                                label(attrs().cls("search-field"),
                                                        JavaHireIcons.pin(),
                                                        input(attrs().type("text").name("location")
                                                                .placeholder("City or remote")
                                                                .ariaLabel("Location"))),
                                                button(attrs().cls("btn btn-ink").type("submit"), "Search")
                                        ),
                                        div(attrs().cls("hero-links"),
                                                span("Trending:"),
                                                a(attrs().href("/jobs?category=" + enc("Software Engineering")), "Engineering"),
                                                a(attrs().href("/jobs?category=" + enc("Design & Creative")), "Design"),
                                                a(attrs().href("/jobs?category=" + enc("Marketing & Growth")), "Marketing"),
                                                a(attrs().href("/jobs?category=" + enc("Data & AI")), "Data & AI"),
                                                a(attrs().href("/jobs?workMode=REMOTE"), "Remote")
                                        ),
                                        div(attrs().cls("metric-ledger"),
                                                ledgerItem(stats.openJobs(), "Open roles"),
                                                ledgerItem(stats.jobsByCategory().size(), "Categories"),
                                                ledgerItem("3 + 1", "Live feeds + Direct"),
                                                ledgerItem("0 KB", "Client JavaScript")
                                        )
                                ),
                                aside(attrs().cls("hero-sheet").ariaLabel("Latest open roles"),
                                        div(attrs().cls("sheet-head"),
                                                span(raw("<span class=\"live-dot\" style=\"margin-right:6px;\"></span>"), text("Latest on the desk")),
                                                span(attrs().cls("tabular"), text(stats.openJobs() + " active"))),
                                        fragment(livePreviewRows),
                                        a(attrs().cls("sheet-foot").href("/jobs"),
                                                span("Explore full directory"),
                                                span(attrs().style("display:inline-flex; align-items:center; gap:4px;"),
                                                        text("View all " + stats.openJobs()), JavaHireIcons.arrowRight()))
                                )
                        )
                ),

                // Compact Category Index with real counts
                section(attrs().cls("section-tight section-rule"),
                        div(attrs().cls("container"),
                                div(attrs().cls("section-head").style("margin-bottom:16px;"),
                                        div(
                                                h2("Browse by discipline"),
                                                p("Live counts across engineering, business, creative, and operations roles.")
                                        ),
                                        a(attrs().cls("btn btn-outline btn-sm").href("/jobs?source=external"), "External feeds only")
                                ),
                                div(attrs().cls("cat-index"), catPills)
                        )
                ),

                // Pure-CSS 3D Cylindrical Scroll Carousel (Obsidian Stage — zero JS)
                carousel3d(showcaseJobs, stats.openJobs()),

                // Featured Grid
                section(attrs().cls("section-tight section-rule"),
                        div(attrs().cls("container"),
                                div(attrs().cls("section-head"),
                                        div(
                                                h2("Featured openings"),
                                                p("Curated direct listings with native resume upload and interview tracking.")
                                        ),
                                        a(attrs().cls("btn btn-ink btn-sm").href("/jobs"),
                                                text("All " + stats.openJobs() + " roles"), JavaHireIcons.arrowRight())
                                ),
                                div(attrs().cls("grid-3"),
                                        featuredJobs.stream().map(j -> jobCard(j, false, false, "View")).toList())
                        )
                ),

                // Why Pure Java (Crisp Swiss Trio)
                section(attrs().cls("section section-rule"),
                        div(attrs().cls("container"),
                                div(attrs().cls("section-head"),
                                        div(
                                                h2("Engineered without compromises"),
                                                p("Not a starter template — a production system written almost entirely in Java 25.")
                                        )
                                ),
                                div(attrs().cls("grid-3"),
                                        archCard(JavaHireIcons.cpu(), "Pure Java 25 HTML DSL",
                                                "Every page, table, filter, SVG icon, and CSS stylesheet is emitted from strongly-typed Java classes with strict HTML escaping — zero .html, .css, or .js files."),
                                        archCard(JavaHireIcons.globe(), "Live Multi-Feed Aggregation",
                                                "Virtual Thread scheduler pulls open jobs across every discipline from Remotive, Jobicy, and Arbeitnow with idempotent Flyway-backed deduplication."),
                                        archCard(JavaHireIcons.shield(), "Enterprise Security & API",
                                                "Dual Spring Security filter chains, BCrypt(12), magic-byte resume checks, RFC 7807 ProblemDetail errors, and OpenAPI 3.1 Swagger docs.")
                                )
                        )
                ),

                // Obsidian CTA Band
                section(attrs().cls("section-tight"),
                        div(attrs().cls("container"),
                                div(attrs().cls("cta-banner"),
                                        div(
                                                h2("Hiring across any team?"),
                                                p("Publish open roles in under two minutes, screen resumes safely, and move applicants from submission to offer.")
                                        ),
                                        div(attrs().cls("actions-row"),
                                                a(attrs().cls("btn btn-inverse").href("/recruiter/jobs/new"), "Post a role"),
                                                a(attrs().cls("btn btn-inverse-outline").href("/register"), "Create account")
                                        )
                                )
                        )
                )
        );
        return page(ctx, body);
    }

    private static Node ledgerItem(Object num, String label) {
        return div(
                div(attrs().cls("metric-num"), text(num)),
                div(attrs().cls("metric-label"), text(label))
        );
    }

    private static Node catPill(NamedCount nc) {
        return a(attrs().cls("cat-pill").href("/jobs?category=" + enc(nc.label())),
                span(nc.label()),
                span(attrs().cls("cat-count"), Long.toString(nc.count())));
    }

    private static Node archCard(Node icon, String title, String desc) {
        return div(attrs().cls("arch-card"),
                div(attrs().cls("arch-icon"), icon),
                h3(title),
                p(attrs().cls("small muted").style("margin:0;"), desc)
        );
    }

    private static Node carousel3d(List<Job> showcaseJobs, long totalOpen) {
        if (showcaseJobs == null || showcaseJobs.size() < 4) return empty();
        int n = Math.min(showcaseJobs.size(), 10);
        double stepDeg = 360.0 / n;
        List<Node> cards = new java.util.ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            Job j = showcaseJobs.get(i);
            String angle = String.format(java.util.Locale.US, "%.1fdeg", i * stepDeg);
            int colorIdx = i % 8;
            String num = String.format("%02d / %02d", i + 1, n);
            String origin = j.isExternal() ? j.getExternalSourceLabel() : "Direct";
            cards.add(a(attrs()
                            .cls("cyl-card cyl-c" + colorIdx)
                            .href("/jobs/" + j.getId())
                            .style("transform: rotateY(" + angle + ") translateZ(var(--cyl-r));"),
                    div(attrs().cls("cyl-card-top"),
                            span(attrs().cls("cyl-idx"), num),
                            span(attrs().cls("cyl-badge"), origin)),
                    div(attrs().cls("cyl-card-mid"),
                            div(attrs().cls("cyl-cat"), text(j.getCategory())),
                            div(attrs().cls("cyl-role"), text(j.getTitle())),
                            div(attrs().cls("cyl-co"), text(j.getDisplayCompanyName()))),
                    div(attrs().cls("cyl-card-bot"),
                            div(attrs().cls("cyl-meta-line"),
                                    span(j.getWorkMode().getLabel() + " · " + j.getEmploymentType().getLabel()),
                                    span(attrs().cls("cyl-sal"), j.getSalaryDisplay())),
                            div(attrs().cls("cyl-cta-pill"),
                                    span(j.isExternal() ? "View role" : "Apply now"),
                                    JavaHireIcons.arrowRight()))
            ));
        }

        return section(attrs().cls("cyl-track").ariaLabel("Interactive 3D role showcase"),
                div(attrs().cls("cyl-sticky"),
                        div(attrs().cls("container cyl-header"),
                                div(
                                        div(attrs().cls("cyl-kicker"),
                                                raw("<span class=\"live-dot\"></span>"),
                                                text("3D Role Reel · Scroll-Driven CSS")),
                                        h2(attrs().cls("cyl-title"),
                                                text("Spin through "),
                                                span(attrs().cls("serif-accent"), "every discipline."))
                                ),
                                div(attrs().cls("cyl-hint"), text("Scroll ↓ to rotate · Click any card"))
                        ),
                        div(attrs().cls("cyl-stage"),
                                div(attrs().cls("cyl-vignette")),
                                div(attrs().cls("cyl-ring"), cards)
                        ),
                        div(attrs().cls("container cyl-foot"),
                                div(attrs().cls("cyl-progress"), div(attrs().cls("cyl-progress-fill"))),
                                a(attrs().cls("cyl-foot-link").href("/jobs"),
                                        text("All " + totalOpen + " Roles"), JavaHireIcons.arrowRight())
                        )
                )
        );
    }
}

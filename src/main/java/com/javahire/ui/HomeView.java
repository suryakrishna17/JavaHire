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

    public static String render(PageContext ctx, List<Job> featuredJobs, PortalStats stats, List<String> categories) {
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
}

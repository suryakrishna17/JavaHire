package com.javahire.ui;

import com.javahire.domain.Job;
import com.javahire.dto.PortalDtos.PortalStats;
import com.javahire.ui.Html.Node;
import com.javahire.ui.LayoutView.PageContext;

import java.util.List;

import static com.javahire.ui.Html.*;
import static com.javahire.ui.LayoutView.*;

public final class HomeView {

    private HomeView() {}

    public static String render(PageContext ctx, List<Job> featuredJobs, PortalStats stats, List<String> categories) {
        List<Node> catTiles = categories.stream()
                .map(cat -> (Node) a(attrs().cls("cat-tile").href("/jobs?category=" + enc(cat)),
                        span(cat), JavaHireIcons.chevronRight()))
                .toList();

        List<Node> featuredCards = featuredJobs.stream()
                .map(job -> jobCard(job, false, false, "View role"))
                .toList();

        Node body = main(
                section(attrs().cls("hero"),
                        div(attrs().cls("container hero-inner"),
                                div(attrs().cls("hero-eyebrow"),
                                        JavaHireIcons.layersSmall(),
                                        span("All Job Categories · 100% Pure Java 25 Codebase")
                                ),
                                h1("Find your next role across every field and skill."),
                                p(attrs().cls("hero-sub"),
                                        "Discover direct employer postings and live aggregated roles across Engineering, Design, Marketing, Sales, Finance, Product, Support, HR, and Operations — zero templates, zero JavaScript."),
                                form(attrs().cls("hero-search").action("/jobs").method("get").role("search"),
                                        label(attrs().cls("search-field"),
                                                JavaHireIcons.search(),
                                                input(attrs().type("text").name("q")
                                                        .placeholder("Role, skill, or company (e.g. Designer, Marketing, Java, Sales)")
                                                        .ariaLabel("Job title, skill, or company"))
                                        ),
                                        label(attrs().cls("search-field"),
                                                JavaHireIcons.pin(),
                                                input(attrs().type("text").name("location")
                                                        .placeholder("Location or Remote")
                                                        .ariaLabel("Location"))
                                        ),
                                        button(attrs().cls("btn btn-cta").type("submit"), "Search Jobs")
                                ),
                                div(attrs().cls("search-suggestions"),
                                        span("Popular:"),
                                        a(attrs().cls("chip-link").href("/jobs?category=" + enc("Software Engineering")), "Engineering"),
                                        a(attrs().cls("chip-link").href("/jobs?category=" + enc("Design & Creative")), "Design"),
                                        a(attrs().cls("chip-link").href("/jobs?category=" + enc("Marketing & Growth")), "Marketing"),
                                        a(attrs().cls("chip-link").href("/jobs?category=" + enc("Sales & Business")), "Sales"),
                                        a(attrs().cls("chip-link").href("/jobs?workMode=REMOTE"), "Remote"),
                                        a(attrs().cls("chip-link").href("/jobs?employmentType=INTERNSHIP"), "Internships")
                                ),
                                div(attrs().cls("trust-strip"),
                                        stat(stats.openJobs(), "Open Roles"),
                                        stat(stats.totalCompanies(), "Hiring Companies"),
                                        stat(stats.totalApplications(), "Applications Tracked"),
                                        stat("100%", "Pure Java Stack")
                                )
                        )
                ),
                section(attrs().cls("section-tight"),
                        div(attrs().cls("container"),
                                div(attrs().cls("section-head"),
                                        div(
                                                h2("Explore by specialty"),
                                                p("Filter live opportunities across every industry and discipline.")
                                        ),
                                        a(attrs().cls("btn btn-outline btn-sm").href("/jobs"), "View all roles")
                                ),
                                div(attrs().cls("grid-4"), catTiles)
                        )
                ),
                section(attrs().cls("section-tight"),
                        div(attrs().cls("container"),
                                div(attrs().cls("section-head"),
                                        div(
                                                h2("Featured opportunities"),
                                                p("Hand-reviewed roles from verified hiring teams.")
                                        ),
                                        a(attrs().cls("btn btn-primary btn-sm").href("/jobs"), "Browse full directory")
                                ),
                                div(attrs().cls("grid-3"), featuredCards)
                        )
                ),
                section(attrs().cls("section"),
                        div(attrs().cls("container"),
                                div(attrs().cls("section-head"),
                                        div(
                                                h2("Built completely in Java"),
                                                p("UI DSL, CSS theme, SVG icons, REST API, security, migrations, events, and live job sync — every layer runs on the JVM.")
                                        )
                                ),
                                div(attrs().cls("grid-3"),
                                        div(attrs().cls("card"),
                                                h3("Virtual Threads & Sealed Events"),
                                                p(attrs().cls("small"), "High-concurrency request handling on Java 25 Virtual Threads paired with exhaustive switch pattern matching over sealed domain events.")
                                        ),
                                        div(attrs().cls("card"),
                                                h3("Hardened Security & RBAC"),
                                                p(attrs().cls("small"), "BCrypt(12) hashing, CSRF protection, strict Seeker/Recruiter/Admin authorization, magic-byte resume checks, and path-traversal guards.")
                                        ),
                                        div(attrs().cls("card"),
                                                h3("Live Feeds, Flyway & OpenAPI"),
                                                p(attrs().cls("small"), "Auto-syncs Remotive, Jobicy & Arbeitnow every 6 hours, runs Flyway migrations on Neon PostgreSQL, and ships OpenAPI 3.1 docs.")
                                        )
                                )
                        )
                ),
                section(attrs().cls("section-tight"),
                        div(attrs().cls("container"),
                                div(attrs().cls("cta-banner"),
                                        div(
                                                h2("Hiring across any team?"),
                                                p("Post roles, screen candidates, schedule interviews, and advance applicants through a structured pipeline in minutes.")
                                        ),
                                        div(attrs().cls("actions-row"),
                                                a(attrs().cls("btn btn-cta").href("/recruiter/jobs/new"), "Post a Job"),
                                                a(attrs().cls("btn btn-outline").href("/register"), "Create Account")
                                        )
                                )
                        )
                )
        );
        return page(ctx, body);
    }

    private static Node stat(Object value, String label) {
        return div(
                div(attrs().cls("trust-stat-value"), text(value)),
                div(attrs().cls("trust-stat-label"), text(label))
        );
    }
}

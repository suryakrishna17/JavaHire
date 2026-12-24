package com.javahire.ui;

import com.javahire.domain.*;
import com.javahire.dto.PortalDtos.JavaRuntimeSnapshot;
import com.javahire.dto.PortalDtos.NamedCount;
import com.javahire.dto.PortalDtos.PortalStats;
import com.javahire.ui.Html.Node;
import com.javahire.ui.LayoutView.PageContext;

import java.util.Arrays;
import java.util.List;

import static com.javahire.ui.Html.*;
import static com.javahire.ui.LayoutView.*;

public final class AdminView {

    private AdminView() {}

    private static Node subnav(String active, long pendingJobs) {
        String modLabel = pendingJobs >= 0 ? "Job Moderation (" + pendingJobs + ")" : "Job Moderation";
        return nav(attrs().cls("subnav").ariaLabel("Admin navigation"),
                a(attrs().cls("dashboard".equals(active) ? "active" : "").href("/admin/dashboard"), "Overview & JVM"),
                a(attrs().cls("jobs".equals(active) ? "active" : "").href("/admin/jobs"), modLabel),
                a(attrs().cls("users".equals(active) ? "active" : "").href("/admin/users"), "Users"),
                a(attrs().cls("audit".equals(active) ? "active" : "").href("/admin/audit"), "Audit Logs")
        );
    }

    public static String dashboard(PageContext ctx, PortalStats stats, JavaRuntimeSnapshot rt, List<AuditLog> recentAudit) {
        Node runtimeCard = section(attrs().cls("runtime-panel").style("margin-bottom:24px;"),
                div(attrs().style("display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:8px;"),
                        h3(attrs().style("margin:0;"), "Live Java Runtime Telemetry"),
                        span(attrs().cls("badge badge-open"), rt.virtualThreadsEnabled() ? "Virtual Threads: ON" : "Virtual Threads: OFF")
                ),
                div(attrs().cls("runtime-grid"),
                        rtCell("JDK Version", rt.javaVersion()),
                        rtCell("Spring Boot", rt.springBootVersion()),
                        rtCell("Active Profile", rt.activeProfile()),
                        rtCell("JVM Heap Usage", rt.heapUsedMb() + " MB / " + rt.heapMaxMb() + " MB (" + rt.heapUsagePercent() + "%)"),
                        rtCell("Live Threads / CPUs", rt.liveThreadCount() + " threads · " + rt.availableProcessors() + " cores"),
                        rtCell("Database Engine", rt.databaseProduct())
                ),
                div(attrs().cls("small").style("color:#94A3B8; margin-top:12px;"),
                        text("Uptime: " + rt.uptimeSeconds() + "s · Vendor: " + rt.javaVendor() + " · Metrics JSON: "),
                        a(attrs().style("color:#38BDF8;").href("/api/v1/admin/runtime").target("_blank"), "/api/v1/admin/runtime"))
        );

        Node body = fragment(
                section(attrs().cls("page-header"),
                        div(attrs().cls("container page-header-inner"),
                                div(h1("Platform Admin Console"), p(attrs().cls("small"), "Live hiring analytics, job moderation, user governance, and JVM 25 telemetry.")),
                                a(attrs().cls("btn btn-outline btn-sm").href("/swagger-ui.html").target("_blank").rel("noopener"), "Open Swagger API")
                        )
                ),
                main(attrs().cls("section-tight"),
                        div(attrs().cls("container"),
                                subnav("dashboard", stats.pendingJobs()),
                                div(attrs().cls("grid-4").style("margin-bottom:24px;"),
                                        kpiCard("Total Users", stats.totalUsers(), stats.seekers() + " seekers · " + stats.recruiters() + " recruiters"),
                                        kpiCard("Open Jobs", stats.openJobs(), stats.pendingJobs() + " pending review"),
                                        kpiCard("Applications", stats.totalApplications(), stats.offeredApplications() + " offers extended"),
                                        kpiCard("Companies", stats.totalCompanies(), stats.totalJobs() + " total postings")
                                ),
                                runtimeCard,
                                div(attrs().cls("grid-2").style("margin-bottom:24px;"),
                                        barCard("Open jobs by specialty", stats.jobsByCategory(), "bar-fill", "No open jobs yet."),
                                        barCard("Applications by stage", stats.applicationsByStatus(), "bar-fill bar-fill-green", "No applications yet.")
                                ),
                                section(attrs().cls("card"),
                                        div(attrs().cls("section-head").style("margin-bottom:14px;"),
                                                h3(attrs().style("margin:0;"), "Recent async audit events"),
                                                a(attrs().cls("btn btn-outline btn-sm").href("/admin/audit"), "View all")),
                                        div(attrs().cls("table-wrap").style("border:none;"),
                                                table(
                                                        thead(tr(th("Time"), th("Actor"), th("Action"), th("Details"))),
                                                        tbody(recentAudit.stream().map(log -> (Node) tr(
                                                                td(attrs().cls("mono small"), text(fmtAudit(log.getCreatedAt()))),
                                                                td(attrs().cls("small"), text(log.getActorEmail())),
                                                                td(span(attrs().cls("tag"), log.getAction())),
                                                                td(attrs().cls("small"), text(log.getDetails()))
                                                        )).toList())
                                                ))
                                )
                        )
                )
        );
        return page(ctx, body);
    }

    private static Node rtCell(String k, String v) {
        return div(attrs().cls("runtime-cell"),
                div(attrs().cls("runtime-k"), text(k)),
                div(attrs().cls("runtime-v"), text(v)));
    }

    private static Node barCard(String heading, List<NamedCount> rows, String fillCls, String emptyMsg) {
        Node items = rows.isEmpty()
                ? p(attrs().cls("small muted"), emptyMsg)
                : fragment(rows.stream().map(r -> (Node) div(attrs().cls("bar-row"),
                        div(attrs().cls("bar-row-head"), span(r.label()), strong(Long.toString(r.count()))),
                        div(attrs().cls("bar-track"), div(attrs().cls(fillCls).style("width:" + r.percent() + "%")))
                )).toList());
        return section(attrs().cls("card"), h3(heading), items);
    }

    public static String jobs(PageContext ctx, List<Job> jobs) {
        Node body = fragment(
                section(attrs().cls("page-header"),
                        div(attrs().cls("container page-header-inner"),
                                div(h1("Job Moderation Queue"), p(attrs().cls("small"), "Review pending submissions, toggle featured placements, and sync live jobs across all categories.")),
                                form(attrs().action("/admin/jobs/sync").method("post"),
                                        csrfInput(ctx.csrf()),
                                        button(attrs().cls("btn btn-cta btn-sm").type("submit"), "Sync Live Jobs Now"))
                        )
                ),
                main(attrs().cls("section-tight"),
                        div(attrs().cls("container"),
                                subnav("jobs", -1),
                                div(attrs().cls("table-wrap"),
                                        table(
                                                thead(tr(th("Job / Company"), th("Status"), th("Featured"), th("Moderate"))),
                                                tbody(jobs.stream().map(job -> (Node) tr(
                                                        td(
                                                                a(attrs().style("font-weight:600;").href("/jobs/" + job.getId()), job.getTitle()),
                                                                div(attrs().cls("small muted"),
                                                                        span(job.getDisplayCompanyName() + " · " + job.getLocation()),
                                                                        iff(job.isExternal(), span(attrs().cls("badge badge-submitted").style("margin-left:4px; padding:1px 6px;"), job.getExternalSourceLabel()))),
                                                                iff(job.getModerationNote() != null, div(attrs().cls("small muted"), text("Note: " + job.getModerationNote())))
                                                        ),
                                                        td(statusBadge(job.getStatus().name(), job.getStatus().getLabel())),
                                                        td(job.isFeatured() ? span(attrs().cls("tag tag-featured"), "Featured") : span(attrs().cls("small muted"), "Standard")),
                                                        td(form(attrs().cls("actions-row").action("/admin/jobs/" + job.getId() + "/moderate").method("post"),
                                                                csrfInput(ctx.csrf()),
                                                                select(attrs().cls("form-control").name("status").style("width:auto; min-height:36px; padding:4px 8px; font-size:0.84rem;"),
                                                                        Arrays.stream(JobStatus.values()).map(st -> (Node) option(attrs().value(st.name()).selected(st == job.getStatus()), st.getLabel())).toList()),
                                                                label(attrs().cls("small").style("display:inline-flex; align-items:center; gap:4px;"),
                                                                        input(attrs().type("checkbox").name("featured").value("true").checked(job.isFeatured())), text(" Featured")),
                                                                input(attrs().cls("form-control").type("text").name("note").placeholder("Optional note").style("width:150px; min-height:36px; padding:4px 8px; font-size:0.84rem;")),
                                                                button(attrs().cls("btn btn-primary btn-sm").type("submit"), "Apply")))
                                                )).toList())
                                        ))
                        )
                )
        );
        return page(ctx, body);
    }

    public static String users(PageContext ctx, List<User> users) {
        Node body = fragment(
                section(attrs().cls("page-header"),
                        div(attrs().cls("container"), h1("User Directory"), p(attrs().cls("small"), "Audit registered candidates, recruiters, and administrators."))),
                main(attrs().cls("section-tight"),
                        div(attrs().cls("container"),
                                subnav("users", -1),
                                div(attrs().cls("table-wrap"),
                                        table(
                                                thead(tr(th("Name"), th("Email"), th("Role"), th("Status"), th("Joined"), th("Action"))),
                                                tbody(users.stream().map(u -> (Node) tr(
                                                        td(attrs().style("font-weight:600;"), text(u.getFullName())),
                                                        td(attrs().cls("mono small"), text(u.getEmail())),
                                                        td(span(attrs().cls("tag"), u.getRole().getLabel())),
                                                        td(statusBadge(u.isEnabled() ? "enabled" : "disabled", u.isEnabled() ? "Active" : "Suspended")),
                                                        td(attrs().cls("small muted"), text(fmtDate(u.getCreatedAt()))),
                                                        td(form(attrs().cls("inline-form").action("/admin/users/" + u.getId() + "/toggle").method("post"),
                                                                csrfInput(ctx.csrf()),
                                                                input(attrs().type("hidden").name("enabled").value(Boolean.toString(!u.isEnabled()))),
                                                                button(attrs().cls("btn btn-sm " + (u.isEnabled() ? "btn-danger" : "btn-cta")).type("submit"),
                                                                        u.isEnabled() ? "Suspend" : "Enable")))
                                                )).toList())
                                        ))
                        )
                )
        );
        return page(ctx, body);
    }

    public static String audit(PageContext ctx, List<AuditLog> logs) {
        Node body = fragment(
                section(attrs().cls("page-header"),
                        div(attrs().cls("container"), h1("Audit Logs"), p(attrs().cls("small"), "Immutable event trail recorded asynchronously on Java Virtual Threads via sealed domain events."))),
                main(attrs().cls("section-tight"),
                        div(attrs().cls("container"),
                                subnav("audit", -1),
                                div(attrs().cls("table-wrap"),
                                        table(
                                                thead(tr(th("Timestamp (UTC)"), th("Actor"), th("Action"), th("Entity"), th("Details"))),
                                                tbody(logs.stream().map(log -> (Node) tr(
                                                        td(attrs().cls("mono small"), text(fmtAudit(log.getCreatedAt()))),
                                                        td(attrs().cls("small"), text(log.getActorEmail())),
                                                        td(span(attrs().cls("tag"), log.getAction())),
                                                        td(attrs().cls("small muted"), text(log.getEntityType() + (log.getEntityId() != null ? " #" + log.getEntityId() : ""))),
                                                        td(attrs().cls("small"), text(log.getDetails()))
                                                )).toList())
                                        ))
                        )
                )
        );
        return page(ctx, body);
    }
}

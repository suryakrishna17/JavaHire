package com.javahire.ui;

import com.javahire.domain.JobApplication;
import com.javahire.domain.SavedJob;
import com.javahire.domain.User;
import com.javahire.ui.Html.Node;
import com.javahire.ui.LayoutView.PageContext;

import java.util.List;

import static com.javahire.ui.Html.*;
import static com.javahire.ui.LayoutView.*;

public final class SeekerView {

    private SeekerView() {}

    private static Node subnav(String active, int savedCount) {
        String savedLabel = savedCount >= 0 ? "Saved Jobs (" + savedCount + ")" : "Saved Jobs";
        return nav(attrs().cls("subnav").ariaLabel("Candidate navigation"),
                a(attrs().cls("dashboard".equals(active) ? "active" : "").href("/seeker/dashboard"), "My Applications"),
                a(attrs().cls("saved".equals(active) ? "active" : "").href("/seeker/saved"), savedLabel),
                a(attrs().cls("profile".equals(active) ? "active" : "").href("/seeker/profile"), "Profile & Resume")
        );
    }

    public static String dashboard(PageContext ctx, User user, List<JobApplication> apps,
                                   int savedCount, long shortlisted, long interviews, long offers) {
        Node content = apps.isEmpty()
                ? div(attrs().cls("empty-state"),
                        h3("No applications yet"),
                        p(attrs().cls("small"), "Explore open roles across every field and apply in seconds."),
                        a(attrs().cls("btn btn-cta btn-sm").href("/jobs"), "Browse open roles"))
                : div(attrs().cls("table-wrap"),
                        table(
                                thead(tr(th("Role"), th("Company"), th("Status"), th("Resume"), th("Interview / Notes"), th("Actions"))),
                                tbody(apps.stream().map(app -> (Node) tr(
                                        td(
                                                a(attrs().style("font-weight:600;").href("/jobs/" + app.getJob().getId()), app.getJob().getTitle()),
                                                div(attrs().cls("small muted"), text(fmtDate(app.getAppliedAt())))
                                        ),
                                        td(app.getJob().getDisplayCompanyName()),
                                        td(statusBadge(app.getStatus().name(), app.getStatus().getLabel())),
                                        td(a(attrs().cls("small").href("/resumes/applications/" + app.getId()), app.getResumeFilename())),
                                        td(attrs().cls("small"),
                                                iff(app.getInterviewAt() != null, div(strong("Interview: "), text(fmtDateTime(app.getInterviewAt()) + " UTC"))),
                                                iff(app.getRecruiterNotes() != null, div(attrs().cls("muted"), text(app.getRecruiterNotes()))),
                                                iff(app.getInterviewAt() == null && app.getRecruiterNotes() == null, span(attrs().cls("muted"), "—"))
                                        ),
                                        td(app.getStatus().isWithdrawable()
                                                ? form(attrs().cls("inline-form").action("/seeker/applications/" + app.getId() + "/withdraw").method("post"),
                                                        csrfInput(ctx.csrf()),
                                                        button(attrs().cls("btn btn-danger btn-sm").type("submit"), "Withdraw"))
                                                : span(attrs().cls("small muted"), "Final"))
                                )).toList())
                        ));

        Node body = fragment(
                section(attrs().cls("page-header"),
                        div(attrs().cls("container page-header-inner"),
                                div(
                                        h1("Welcome, " + user.getFullName()),
                                        p(attrs().cls("small"), user.getHeadline() != null ? user.getHeadline() : "Track your applications and manage your JavaHire profile.")
                                ),
                                a(attrs().cls("btn btn-primary").href("/jobs"), "Find More Jobs")
                        )
                ),
                main(attrs().cls("section-tight"),
                        div(attrs().cls("container"),
                                subnav("dashboard", savedCount),
                                div(attrs().cls("grid-4").style("margin-bottom:24px;"),
                                        kpiCard("Applications", apps.size(), null),
                                        kpiCard("Shortlisted", shortlisted, null),
                                        kpiCard("Interviews", interviews, null),
                                        kpiCard("Offers", offers, null)
                                ),
                                content
                        )
                )
        );
        return page(ctx, body);
    }

    public static String saved(PageContext ctx, List<SavedJob> savedJobs) {
        Node content = savedJobs.isEmpty()
                ? div(attrs().cls("empty-state"),
                        h3("No saved jobs yet"),
                        p(attrs().cls("small"), "Click \"Save job\" on any listing to keep it handy here."),
                        a(attrs().cls("btn btn-outline btn-sm").href("/jobs"), "Explore roles"))
                : div(attrs().cls("grid-3"), savedJobs.stream().map(item -> (Node) article(attrs().cls("card job-card"),
                        div(attrs().cls("company-row"),
                                div(attrs().cls("company-avatar"), text(item.getJob().getDisplayCompanyInitials())),
                                div(
                                        div(attrs().cls("small muted"), text(item.getJob().getDisplayCompanyName())),
                                        a(attrs().cls("job-title-link").href("/jobs/" + item.getJob().getId()), item.getJob().getTitle())
                                )
                        ),
                        div(attrs().cls("job-meta"),
                                span(item.getJob().getLocation()),
                                span(item.getJob().getSalaryDisplay())
                        ),
                        div(attrs().cls("job-card-footer"),
                                a(attrs().cls("btn btn-primary btn-sm").href("/jobs/" + item.getJob().getId()), "View & Apply"),
                                form(attrs().cls("inline-form").action("/jobs/" + item.getJob().getId() + "/save").method("post"),
                                        csrfInput(ctx.csrf()),
                                        button(attrs().cls("btn btn-ghost btn-sm").type("submit"), "Remove"))
                        )
                )).toList());

        Node body = fragment(
                section(attrs().cls("page-header"),
                        div(attrs().cls("container page-header-inner"),
                                div(h1("Saved Jobs"), p(attrs().cls("small"), "Roles you bookmarked for later review.")),
                                a(attrs().cls("btn btn-primary btn-sm").href("/jobs"), "Browse Jobs")
                        )
                ),
                main(attrs().cls("section-tight"),
                        div(attrs().cls("container"), subnav("saved", savedJobs.size()), content))
        );
        return page(ctx, body);
    }

    public static String profile(PageContext ctx, User user) {
        Node body = fragment(
                section(attrs().cls("page-header"),
                        div(attrs().cls("container"),
                                h1("Profile & Default Resume"),
                                p(attrs().cls("small"), "Keep your details current for faster one-click applications.")
                        )
                ),
                main(attrs().cls("section-tight"),
                        div(attrs().cls("container"),
                                subnav("profile", -1),
                                form(attrs().cls("card").style("max-width:760px; padding:28px;").action("/seeker/profile").method("post").enctype("multipart/form-data"),
                                        csrfInput(ctx.csrf()),
                                        div(attrs().cls("form-row"),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("fullName"), "Full name"),
                                                        input(attrs().cls("form-control").id("fullName").name("fullName").value(user.getFullName()).required())),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("location"), "Location"),
                                                        input(attrs().cls("form-control").id("location").name("location").value(user.getLocation()).placeholder("Bengaluru / Remote")))
                                        ),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("headline"), "Professional headline"),
                                                input(attrs().cls("form-control").id("headline").name("headline").value(user.getHeadline()).placeholder("Product Designer, Java Engineer, etc."))),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("skills"), "Core skills (comma-separated)"),
                                                input(attrs().cls("form-control").id("skills").name("skills").value(user.getSkills()).placeholder("Java 25, Spring Boot, SQL, Figma, SEO..."))),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("portfolioUrl"), "Portfolio / GitHub / LinkedIn URL"),
                                                input(attrs().cls("form-control").id("portfolioUrl").name("portfolioUrl").type("url").value(user.getPortfolioUrl()).placeholder("https://github.com/username"))),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("bio"), "Short bio"),
                                                textarea(attrs().cls("form-control").id("bio").name("bio").rows(4).placeholder("Summarize your experience and target roles..."), user.getBio())),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label"), "Default resume (PDF, DOC, DOCX · max 5 MB)"),
                                                iff(user.getDefaultResumeName() != null,
                                                        div(attrs().cls("small").style("margin-bottom:8px;"),
                                                                text("Current file: "), a(attrs().href("/resumes/profile"), user.getDefaultResumeName()))),
                                                div(attrs().cls("file-drop"),
                                                        input(attrs().type("file").name("defaultResume").accept(".pdf,.doc,.docx")))),
                                        button(attrs().cls("btn btn-primary").type("submit"), "Save Profile")
                                )
                        )
                )
        );
        return page(ctx, body);
    }
}

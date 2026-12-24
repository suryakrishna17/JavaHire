package com.javahire.ui;

import com.javahire.domain.*;
import com.javahire.dto.PortalDtos.JobWriteRequest;
import com.javahire.ui.Html.Node;
import com.javahire.ui.LayoutView.PageContext;
import org.springframework.validation.BindingResult;

import java.util.List;
import java.util.Map;

import static com.javahire.ui.Html.*;
import static com.javahire.ui.LayoutView.*;

public final class RecruiterView {

    private RecruiterView() {}

    private static Node subnav(String active) {
        return nav(attrs().cls("subnav").ariaLabel("Recruiter navigation"),
                a(attrs().cls("dashboard".equals(active) ? "active" : "").href("/recruiter/dashboard"), "Posted Jobs"),
                a(attrs().cls("new".equals(active) ? "active" : "").href("/recruiter/jobs/new"), "Post a Job"),
                a(attrs().cls("company".equals(active) ? "active" : "").href("/recruiter/company"), "Company Profile")
        );
    }

    public static String dashboard(PageContext ctx, Company company, List<Job> jobs,
                                   Map<Long, Integer> appCounts, long openCount, long pendingCount, int totalApplicants) {
        Node content = jobs.isEmpty()
                ? div(attrs().cls("empty-state"),
                        h3("No jobs posted yet"),
                        p(attrs().cls("small"), "Publish your first role to start receiving qualified applications."),
                        a(attrs().cls("btn btn-cta btn-sm").href("/recruiter/jobs/new"), "Post your first job"))
                : div(attrs().cls("table-wrap"),
                        table(
                                thead(tr(th("Title"), th("Status"), th("Applicants"), th("Views"), th("Salary"), th("Actions"))),
                                tbody(jobs.stream().map(job -> (Node) tr(
                                        td(
                                                a(attrs().style("font-weight:600;").href("/jobs/" + job.getId()), job.getTitle()),
                                                div(attrs().cls("small muted"), text(job.getLocation() + " · " + job.getWorkMode().getLabel()))
                                        ),
                                        td(statusBadge(job.getStatus().name(), job.getStatus().getLabel())),
                                        td(a(attrs().cls("btn btn-outline btn-sm").href("/recruiter/jobs/" + job.getId() + "/applicants"),
                                                appCounts.getOrDefault(job.getId(), 0) + " applicants")),
                                        td(attrs().cls("mono small"), text(job.getViewCount())),
                                        td(attrs().cls("small"), text(job.getSalaryDisplay())),
                                        td(div(attrs().cls("actions-row"),
                                                a(attrs().cls("btn btn-outline btn-sm").href("/recruiter/jobs/" + job.getId() + "/edit"), "Edit"),
                                                iff(job.getStatus() == JobStatus.OPEN,
                                                        form(attrs().cls("inline-form").action("/recruiter/jobs/" + job.getId() + "/close").method("post"),
                                                                csrfInput(ctx.csrf()),
                                                                button(attrs().cls("btn btn-warn btn-sm").type("submit"), "Close"))),
                                                form(attrs().cls("inline-form").action("/recruiter/jobs/" + job.getId() + "/delete").method("post"),
                                                        csrfInput(ctx.csrf()),
                                                        button(attrs().cls("btn btn-danger btn-sm").type("submit"), "Delete"))
                                        ))
                                )).toList())
                        ));

        Node body = fragment(
                section(attrs().cls("page-header"),
                        div(attrs().cls("container page-header-inner"),
                                div(h1(company.getName()), p(attrs().cls("small"), "Manage open job postings, review candidates, and advance interviews.")),
                                a(attrs().cls("btn btn-cta").href("/recruiter/jobs/new"), "+ Post a New Job")
                        )
                ),
                main(attrs().cls("section-tight"),
                        div(attrs().cls("container"),
                                subnav("dashboard"),
                                div(attrs().cls("grid-4").style("margin-bottom:24px;"),
                                        kpiCard("Total Postings", jobs.size(), null),
                                        kpiCard("Live Open", openCount, null),
                                        kpiCard("Pending Review", pendingCount, null),
                                        kpiCard("Applicants", totalApplicants, null)
                                ),
                                content
                        )
                )
        );
        return page(ctx, body);
    }

    public static String jobForm(PageContext ctx, JobWriteRequest f, Long jobId, String pageTitle,
                                 List<String> categories, BindingResult errors) {
        String action = jobId != null ? "/recruiter/jobs/" + jobId : "/recruiter/jobs";
        Node body = fragment(
                section(attrs().cls("page-header"),
                        div(attrs().cls("container page-header-inner"),
                                div(h1(pageTitle), p(attrs().cls("small"), "New postings submitted by recruiters enter admin moderation before going live.")),
                                a(attrs().cls("btn btn-outline btn-sm").href("/recruiter/dashboard"), "Back to dashboard")
                        )
                ),
                main(attrs().cls("section-tight"),
                        div(attrs().cls("container"),
                                form(attrs().cls("card").style("max-width:860px; padding:28px;").action(action).method("post"),
                                        csrfInput(ctx.csrf()),
                                        div(attrs().cls("form-row"),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("title"), "Job title"),
                                                        input(attrs().cls("form-control").id("title").name("title").value(f.title()).required().maxlength(160)),
                                                        AuthView.fieldError(errors, "title")),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("category"), "Specialty"),
                                                        select(attrs().cls("form-control").id("category").name("category"),
                                                                categories.stream().map(c -> (Node) option(attrs().value(c).selected(c.equals(f.category())), c)).toList()))
                                        ),
                                        div(attrs().cls("form-row-3"),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("location"), "Location"),
                                                        input(attrs().cls("form-control").id("location").name("location").value(f.location()).required())),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("workMode"), "Work mode"),
                                                        select(attrs().cls("form-control").id("workMode").name("workMode"),
                                                                java.util.Arrays.stream(WorkMode.values()).map(m -> (Node) option(attrs().value(m.name()).selected(m == f.workMode()), m.getLabel())).toList())),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("employmentType"), "Employment type"),
                                                        select(attrs().cls("form-control").id("employmentType").name("employmentType"),
                                                                java.util.Arrays.stream(EmploymentType.values()).map(t -> (Node) option(attrs().value(t.name()).selected(t == f.employmentType()), t.getLabel())).toList()))
                                        ),
                                        div(attrs().cls("form-row-3"),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("experienceLevel"), "Experience level"),
                                                        select(attrs().cls("form-control").id("experienceLevel").name("experienceLevel"),
                                                                java.util.Arrays.stream(ExperienceLevel.values()).map(e -> (Node) option(attrs().value(e.name()).selected(e == f.experienceLevel()), e.getLabel())).toList())),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("salaryMin"), "Min salary"),
                                                        input(attrs().cls("form-control").id("salaryMin").name("salaryMin").type("number").min("0").value(f.salaryMin()))),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("salaryMax"), "Max salary"),
                                                        input(attrs().cls("form-control").id("salaryMax").name("salaryMax").type("number").min("0").value(f.salaryMax())))
                                        ),
                                        div(attrs().cls("form-row"),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("currency"), "Currency"),
                                                        select(attrs().cls("form-control").id("currency").name("currency"),
                                                                option(attrs().value("USD").selected("USD".equals(f.currency())), "USD ($)"),
                                                                option(attrs().value("EUR").selected("EUR".equals(f.currency())), "EUR (€)"),
                                                                option(attrs().value("GBP").selected("GBP".equals(f.currency())), "GBP (£)"),
                                                                option(attrs().value("INR").selected("INR".equals(f.currency())), "INR (₹)"))),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("expiresAt"), "Application deadline"),
                                                        input(attrs().cls("form-control").id("expiresAt").name("expiresAt").type("date").value(f.expiresAt())))
                                        ),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("skills"), "Skills (comma-separated)"),
                                                input(attrs().cls("form-control").id("skills").name("skills").value(f.skills()).required().maxlength(500))),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("summary"), "Short summary (max 320 chars)"),
                                                input(attrs().cls("form-control").id("summary").name("summary").value(f.summary()).required().maxlength(320))),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("description"), "Role overview"),
                                                textarea(attrs().cls("form-control").id("description").name("description").rows(5).required(), f.description())),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("responsibilities"), "Responsibilities (optional)"),
                                                textarea(attrs().cls("form-control").id("responsibilities").name("responsibilities").rows(4), f.responsibilities())),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("requirements"), "Requirements (optional)"),
                                                textarea(attrs().cls("form-control").id("requirements").name("requirements").rows(4), f.requirements())),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("benefits"), "Benefits (optional)"),
                                                textarea(attrs().cls("form-control").id("benefits").name("benefits").rows(3), f.benefits())),
                                        div(attrs().cls("actions-row"),
                                                button(attrs().cls("btn btn-cta").type("submit"), jobId != null ? "Save Changes" : "Submit Job Posting"),
                                                a(attrs().cls("btn btn-outline").href("/recruiter/dashboard"), "Cancel"))
                                )
                        )
                )
        );
        return page(ctx, body);
    }

    public static String company(PageContext ctx, Company c) {
        Node body = fragment(
                section(attrs().cls("page-header"),
                        div(attrs().cls("container"), h1("Company Profile"), p(attrs().cls("small"), "Shown on every direct role posted by your organization."))),
                main(attrs().cls("section-tight"),
                        div(attrs().cls("container"),
                                subnav("company"),
                                form(attrs().cls("card").style("max-width:740px; padding:28px;").action("/recruiter/company").method("post"),
                                        csrfInput(ctx.csrf()),
                                        div(attrs().cls("form-row"),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("name"), "Company name"),
                                                        input(attrs().cls("form-control").id("name").name("name").value(c.getName()).required())),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("industry"), "Industry"),
                                                        input(attrs().cls("form-control").id("industry").name("industry").value(c.getIndustry()).required()))
                                        ),
                                        div(attrs().cls("form-row"),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("sizeBand"), "Company size"),
                                                        input(attrs().cls("form-control").id("sizeBand").name("sizeBand").value(c.getSizeBand()).placeholder("51–200"))),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("location"), "Headquarters"),
                                                        input(attrs().cls("form-control").id("location").name("location").value(c.getLocation())))
                                        ),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("website"), "Website URL"),
                                                input(attrs().cls("form-control").id("website").name("website").type("url").value(c.getWebsite()))),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("description"), "About the company"),
                                                textarea(attrs().cls("form-control").id("description").name("description").rows(4), c.getDescription())),
                                        button(attrs().cls("btn btn-primary").type("submit"), "Save Company Profile")
                                )
                        )
                )
        );
        return page(ctx, body);
    }

    public static String applicants(PageContext ctx, Job job, List<JobApplication> apps) {
        Node list = apps.isEmpty()
                ? div(attrs().cls("empty-state"), h3("No applicants yet"), p(attrs().cls("small"), "Candidates who apply to this role will appear here with their resumes."))
                : div(attrs().style("display:grid; gap:16px;"), apps.stream().map(app -> {
                    var allowed = app.getStatus().allowedRecruiterTransitions();
                    List<Node> stageOptions = new java.util.ArrayList<>();
                    stageOptions.add(option(attrs().value(app.getStatus().name()).selected(true), app.getStatus().getLabel() + " (keep)"));
                    for (ApplicationStatus next : allowed) {
                        stageOptions.add(option(attrs().value(next.name()), next.getLabel()));
                    }
                    return (Node) article(attrs().cls("card"),
                            div(attrs().style("display:flex; justify-content:space-between; align-items:flex-start; gap:16px; flex-wrap:wrap; margin-bottom:14px;"),
                                    div(
                                            h3(attrs().style("margin-bottom:4px;"), app.getApplicant().getFullName()),
                                            div(attrs().cls("small muted"), text(app.getApplicant().getEmail()
                                                    + (app.getApplicant().getHeadline() != null ? " · " + app.getApplicant().getHeadline() : ""))),
                                            div(attrs().cls("small muted").style("margin-top:2px;"), text("Applied " + fmtDateTime(app.getAppliedAt()) + " UTC"))
                                    ),
                                    div(attrs().cls("actions-row"),
                                            statusBadge(app.getStatus().name(), app.getStatus().getLabel()),
                                            a(attrs().cls("btn btn-outline btn-sm").href("/resumes/applications/" + app.getId()), "Download Resume"))
                            ),
                            iff(app.getCoverLetter() != null && !app.getCoverLetter().isBlank(),
                                    div(attrs().cls("card").style("background:var(--bg); padding:12px 14px; margin-bottom:14px;"),
                                            div(attrs().cls("small").style("font-weight:600; margin-bottom:4px;"), text("Cover note")),
                                            div(attrs().cls("small prose-block"), text(app.getCoverLetter())))),
                            iff(app.getInterviewAt() != null,
                                    div(attrs().cls("small muted").style("margin-bottom:12px;"),
                                            strong("Scheduled interview: "), text(fmtDateTime(app.getInterviewAt()) + " UTC"))),
                            allowed.isEmpty()
                                    ? div(attrs().cls("small muted").style("padding-top:10px; border-top:1px solid var(--border);"),
                                            text("Pipeline completed (" + app.getStatus().getLabel() + ")."))
                                    : form(attrs().cls("form-row-3").style("align-items:end; padding-top:12px; border-top:1px solid var(--border);")
                                                    .action("/recruiter/applications/" + app.getId() + "/stage").method("post"),
                                            csrfInput(ctx.csrf()),
                                            div(label(attrs().cls("form-label"), "Move stage"), select(attrs().cls("form-control").name("status"), stageOptions)),
                                            div(label(attrs().cls("form-label"), "Interview time (UTC, optional)"), input(attrs().cls("form-control").type("datetime-local").name("interviewAt"))),
                                            div(label(attrs().cls("form-label"), "Recruiter note"), input(attrs().cls("form-control").type("text").name("notes").value(app.getRecruiterNotes()).placeholder("Feedback or next steps"))),
                                            div(attrs().style("grid-column: 1 / -1;"), button(attrs().cls("btn btn-primary btn-sm").type("submit"), "Update Candidate Stage"))
                                    )
                    );
                }).toList());

        Node body = fragment(
                section(attrs().cls("page-header"),
                        div(attrs().cls("container page-header-inner"),
                                div(
                                        a(attrs().cls("small").href("/recruiter/dashboard"), "← Back to posted jobs"),
                                        h1(attrs().style("margin-top:6px;"), job.getTitle()),
                                        p(attrs().cls("small"), strong(Integer.toString(apps.size())), text(" candidate(s) in pipeline"))
                                ),
                                a(attrs().cls("btn btn-outline btn-sm").href("/jobs/" + job.getId()), "View public listing")
                        )
                ),
                main(attrs().cls("section-tight"), div(attrs().cls("container"), list))
        );
        return page(ctx, body);
    }
}

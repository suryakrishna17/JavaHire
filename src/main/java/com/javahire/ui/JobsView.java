package com.javahire.ui;

import com.javahire.domain.*;
import com.javahire.dto.PortalDtos.JobSearchFilter;
import com.javahire.ui.Html.Node;
import com.javahire.ui.LayoutView.PageContext;
import org.springframework.data.domain.Page;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.javahire.ui.Html.*;
import static com.javahire.ui.LayoutView.*;

public final class JobsView {

    private JobsView() {}

    public static String list(PageContext ctx, Page<Job> jobsPage, JobSearchFilter f,
                              List<String> categories, Set<Long> savedIds) {
        List<Node> catOptions = new ArrayList<>();
        catOptions.add(option(attrs().value(""), "All specialties"));
        for (String c : categories) {
            catOptions.add(option(attrs().value(c).selected(c.equals(f.category())), c));
        }

        List<Node> modeOptions = new ArrayList<>();
        modeOptions.add(option(attrs().value(""), "Any mode"));
        for (WorkMode m : WorkMode.values()) {
            modeOptions.add(option(attrs().value(m.name()).selected(m == f.workMode()), m.getLabel()));
        }

        List<Node> typeOptions = new ArrayList<>();
        typeOptions.add(option(attrs().value(""), "Any type"));
        for (EmploymentType t : EmploymentType.values()) {
            typeOptions.add(option(attrs().value(t.name()).selected(t == f.employmentType()), t.getLabel()));
        }

        List<Node> expOptions = new ArrayList<>();
        expOptions.add(option(attrs().value(""), "Any level"));
        for (ExperienceLevel e : ExperienceLevel.values()) {
            expOptions.add(option(attrs().value(e.name()).selected(e == f.experienceLevel()), e.getLabel()));
        }

        Node results = jobsPage.isEmpty()
                ? div(attrs().cls("empty-state"),
                        h3("No matching roles found"),
                        p(attrs().cls("small"), "Try broadening your keywords or clearing one of the active filters."),
                        a(attrs().cls("btn btn-primary btn-sm").href("/jobs"), "Show all open jobs"))
                : fragment(
                        div(attrs().cls("grid-2"),
                                jobsPage.getContent().stream()
                                        .map(j -> jobCard(j, true, savedIds.contains(j.getId()), "Details"))
                                        .toList()),
                        pagination(jobsPage, f)
                );

        Node body = fragment(
                section(attrs().cls("page-header"),
                        div(attrs().cls("container page-header-inner"),
                                div(
                                        h1("Open Roles Across All Categories"),
                                        p(attrs().cls("small"),
                                                text("Showing "),
                                                strong(Long.toString(jobsPage.getTotalElements())),
                                                text(" live opportunities" + (f.q() != null && !f.q().isBlank() ? " matching “" + f.q() + "”" : "")))
                                ),
                                a(attrs().cls("btn btn-outline btn-sm").href("/jobs"), "Reset filters")
                        )
                ),
                main(attrs().cls("section-tight"),
                        div(attrs().cls("container jobs-layout"),
                                aside(attrs().cls("card filter-panel"),
                                        h3(attrs().style("margin-bottom:14px;"), "Filter Roles"),
                                        form(attrs().action("/jobs").method("get"),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("q"), "Keyword"),
                                                        input(attrs().cls("form-control").id("q").name("q").value(f.q()).placeholder("Designer, Java, Sales..."))),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("location"), "Location"),
                                                        input(attrs().cls("form-control").id("location").name("location").value(f.location()).placeholder("City or Remote"))),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("category"), "Specialty"),
                                                        select(attrs().cls("form-control").id("category").name("category"), catOptions)),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("workMode"), "Work mode"),
                                                        select(attrs().cls("form-control").id("workMode").name("workMode"), modeOptions)),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("employmentType"), "Employment type"),
                                                        select(attrs().cls("form-control").id("employmentType").name("employmentType"), typeOptions)),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("experienceLevel"), "Experience"),
                                                        select(attrs().cls("form-control").id("experienceLevel").name("experienceLevel"), expOptions)),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("minSalary"), "Min salary (annual)"),
                                                        input(attrs().cls("form-control").id("minSalary").name("minSalary").type("number").min("0").step("5000")
                                                                .value(f.minSalary()).placeholder("e.g. 100000"))),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("source"), "Listing source"),
                                                        select(attrs().cls("form-control").id("source").name("source"),
                                                                option(attrs().value("all").selected(f.source() == null || "all".equals(f.source())), "All Sources"),
                                                                option(attrs().value("direct").selected("direct".equals(f.source())), "Direct on JavaHire"),
                                                                option(attrs().value("external").selected("external".equals(f.source())), "Live External Feeds"))),
                                                div(attrs().cls("form-group"),
                                                        label(attrs().cls("form-label").forId("sort"), "Sort by"),
                                                        select(attrs().cls("form-control").id("sort").name("sort"),
                                                                option(attrs().value("newest").selected(f.sort() == null || "newest".equals(f.sort())), "Featured & Newest"),
                                                                option(attrs().value("salary_high").selected("salary_high".equals(f.sort())), "Salary: High to Low"),
                                                                option(attrs().value("salary_low").selected("salary_low".equals(f.sort())), "Salary: Low to High"),
                                                                option(attrs().value("popular").selected("popular".equals(f.sort())), "Most Viewed"))),
                                                button(attrs().cls("btn btn-primary btn-block").type("submit"), "Apply Filters")
                                        )
                                ),
                                section(attrs(), results)
                        )
                )
        );
        return page(ctx, body);
    }

    private static Node pagination(Page<Job> p, JobSearchFilter f) {
        if (p.getTotalPages() <= 1) return empty();
        String base = "/jobs?q=" + enc(f.q())
                + "&category=" + enc(f.category())
                + "&location=" + enc(f.location())
                + "&workMode=" + (f.workMode() == null ? "" : f.workMode().name())
                + "&employmentType=" + (f.employmentType() == null ? "" : f.employmentType().name())
                + "&experienceLevel=" + (f.experienceLevel() == null ? "" : f.experienceLevel().name())
                + "&minSalary=" + (f.minSalary() == null ? "" : f.minSalary())
                + "&sort=" + enc(f.sort())
                + "&source=" + enc(f.source());
        return nav(attrs().cls("pagination").ariaLabel("Pagination"),
                iff(p.hasPrevious(), a(attrs().cls("btn btn-outline btn-sm").href(base + "&page=" + (p.getNumber() - 1)), "Previous")),
                span(attrs().cls("small muted"), text("Page "), strong(Integer.toString(p.getNumber() + 1)), text(" of "), strong(Integer.toString(p.getTotalPages()))),
                iff(p.hasNext(), a(attrs().cls("btn btn-outline btn-sm").href(base + "&page=" + (p.getNumber() + 1)), "Next"))
        );
    }

    public static String detail(PageContext ctx, Job job, User currentUser,
                                boolean saved, boolean alreadyApplied, boolean canApply) {
        Node applyBlock;
        if (job.isExternal()) {
            applyBlock = div(
                    p(attrs().cls("small"), text("This role is synced live from "), strong(job.getExternalSourceLabel()),
                            text(". Apply directly on the employer's official application page.")),
                    a(attrs().cls("btn btn-cta btn-block").href(job.getApplyUrl()).target("_blank").rel("noopener noreferrer"),
                            "Apply on Company Site →")
            );
        } else if (alreadyApplied) {
            applyBlock = div(attrs().cls("alert alert-success").style("margin:0;"),
                    span(text("You have already applied to this role. "), a(attrs().href("/seeker/dashboard"), "Track status")));
        } else if (!ctx.authenticated()) {
            applyBlock = div(
                    p(attrs().cls("small"), "Sign in with a Job Seeker account to upload your resume and track your hiring status live."),
                    a(attrs().cls("btn btn-cta btn-block").href("/login"), "Sign in to Apply"),
                    a(attrs().cls("btn btn-outline btn-block").style("margin-top:8px;").href("/register"), "Create free account")
            );
        } else if (ctx.hasRole("RECRUITER") || ctx.hasRole("ADMIN")) {
            applyBlock = div(
                    p(attrs().cls("small muted"), "You're signed in with a hiring/admin account. Open applicant management from your dashboard."),
                    a(attrs().cls("btn btn-outline btn-block").href("/recruiter/jobs/" + job.getId() + "/applicants"), "Manage Applicants")
            );
        } else if (canApply) {
            applyBlock = form(attrs().action("/jobs/" + job.getId() + "/apply").method("post").enctype("multipart/form-data"),
                    csrfInput(ctx.csrf()),
                    iff(currentUser != null && currentUser.getDefaultResumeName() != null,
                            div(attrs().cls("form-group"),
                                    label(attrs().style("display:flex; align-items:flex-start; gap:8px; cursor:pointer; font-size:0.88rem;"),
                                            input(attrs().type("checkbox").name("useDefaultResume").value("true").checked(true)),
                                            span(text("Use saved resume: "), strong(currentUser == null ? "" : currentUser.getDefaultResumeName()))))),
                    div(attrs().cls("form-group"),
                            div(attrs().cls("file-drop"),
                                    div(attrs().cls("small").style("font-weight:600;"), text("Upload resume (PDF, DOC, DOCX · max 5 MB)")),
                                    input(attrs().type("file").name("resume").accept(".pdf,.doc,.docx"))
                            )),
                    div(attrs().cls("form-group"),
                            label(attrs().cls("form-label").forId("coverLetter"), "Cover note (optional)"),
                            textarea(attrs().cls("form-control").id("coverLetter").name("coverLetter").rows(4)
                                    .placeholder("Share a quick note on your relevant experience or impact..."), "")),
                    button(attrs().cls("btn btn-cta btn-block").type("submit"), "Submit Application")
            );
        } else {
            applyBlock = p(attrs().cls("small muted"), "This position is not currently accepting applications.");
        }

        Node companyCard = job.isExternal()
                ? section(attrs().cls("card").style("padding:22px;"),
                        h3(job.getDisplayCompanyName()),
                        div(attrs().cls("small muted").style("margin-bottom:10px;"), text("Source: " + job.getExternalSourceLabel() + " · " + job.getCategory())),
                        p(attrs().cls("small"), "Live listing synchronized automatically across all job categories by JavaHire's Java 25 Virtual Thread scheduler."))
                : section(attrs().cls("card").style("padding:22px;"),
                        h3(job.getCompany().getName()),
                        div(attrs().cls("small muted").style("margin-bottom:10px;"),
                                text(job.getCompany().getIndustry() + (job.getCompany().getSizeBand() != null ? " · " + job.getCompany().getSizeBand() + " people" : ""))),
                        p(attrs().cls("small"), job.getCompany().getDescription() != null ? job.getCompany().getDescription() : "Verified employer on JavaHire."),
                        iff(job.getCompany().getWebsite() != null,
                                a(attrs().cls("btn btn-outline btn-sm").href(job.getCompany().getWebsite()).target("_blank").rel("noopener noreferrer"), "Company website")));

        Node body = fragment(
                section(attrs().cls("page-header"),
                        div(attrs().cls("container"),
                                a(attrs().cls("small").href("/jobs").style("display:inline-flex; align-items:center; gap:4px; margin-bottom:12px;"),
                                        JavaHireIcons.chevronLeft(), text("Back to all jobs")),
                                div(attrs().cls("page-header-inner"),
                                        div(attrs().cls("company-row"),
                                                div(attrs().cls("company-avatar").style("width:56px; height:56px; font-size:1.1rem;"), text(job.getDisplayCompanyInitials())),
                                                div(
                                                        h1(job.getTitle()),
                                                        div(attrs().cls("job-meta"),
                                                                span(strong(job.getDisplayCompanyName())),
                                                                job.isExternal()
                                                                        ? span(attrs().cls("badge badge-submitted"), "Live · " + job.getExternalSourceLabel())
                                                                        : iff(job.getCompany().isVerified(), span(attrs().cls("badge badge-verified"), "Verified Employer")),
                                                                span(job.getLocation()),
                                                                span(job.getWorkMode().getLabel()),
                                                                span(job.getEmploymentType().getLabel())
                                                        )
                                                )
                                        ),
                                        div(attrs().cls("actions-row"),
                                                statusBadge(job.getStatus().name(), job.getStatus().getLabel()),
                                                iff(ctx.hasRole("SEEKER"),
                                                        form(attrs().cls("inline-form").action("/jobs/" + job.getId() + "/save").method("post"),
                                                                csrfInput(ctx.csrf()),
                                                                button(attrs().cls("btn btn-outline btn-sm").type("submit"), saved ? "Saved ✓" : "Save job")))
                                        )
                                )
                        )
                ),
                main(attrs().cls("section-tight"),
                        div(attrs().cls("container detail-layout"),
                                article(attrs().cls("card").style("padding:28px;"),
                                        div(attrs().cls("grid-3").style("padding-bottom:20px; margin-bottom:20px; border-bottom:1px solid var(--border);"),
                                                div(div(attrs().cls("small muted"), text("Compensation")), div(attrs().cls("salary").style("font-size:1.1rem;"), text(job.getSalaryDisplay()))),
                                                div(div(attrs().cls("small muted"), text("Experience")), div(attrs().style("font-weight:700;"), text(job.getExperienceLevel().getLabel()))),
                                                div(div(attrs().cls("small muted"), text("Specialty")), div(attrs().style("font-weight:700;"), text(job.getCategory())))
                                        ),
                                        h3("About the role"),
                                        p(attrs().cls("prose-block"), job.getDescription()),
                                        optionalSection("Responsibilities", job.getResponsibilities()),
                                        optionalSection("Requirements", job.getRequirements()),
                                        optionalSection("Benefits & perks", job.getBenefits()),
                                        div(attrs().style("margin-top:24px;"),
                                                h3("Key skills"),
                                                div(attrs().cls("tag-row"), job.getSkillList().stream().map(s -> (Node) span(attrs().cls("tag tag-featured"), s)).toList()))
                                ),
                                aside(attrs().style("display:grid; gap:16px;"),
                                        section(attrs().cls("card").style("padding:22px;"),
                                                h3(attrs().style("margin-bottom:8px;"), "Apply for this position"),
                                                applyBlock,
                                                div(attrs().cls("small muted").style("margin-top:14px; display:flex; justify-content:space-between;"),
                                                        span(job.getViewCount() + " views"),
                                                        iff(job.getExpiresAt() != null, span("Closes " + job.getExpiresAt())))
                                        ),
                                        companyCard
                                )
                        )
                )
        );
        return page(ctx, body);
    }

    private static Node optionalSection(String heading, String content) {
        if (content == null || content.isBlank()) return empty();
        return div(attrs().style("margin-top:24px;"), h3(heading), p(attrs().cls("prose-block"), content));
    }
}

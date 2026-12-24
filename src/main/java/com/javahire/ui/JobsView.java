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
        catOptions.add(option(attrs().value(""), "Category: All"));
        for (String c : categories) {
            catOptions.add(option(attrs().value(c).selected(c.equals(f.category())), c));
        }

        List<Node> modeOptions = new ArrayList<>();
        modeOptions.add(option(attrs().value(""), "Mode: Any"));
        for (WorkMode m : WorkMode.values()) {
            modeOptions.add(option(attrs().value(m.name()).selected(m == f.workMode()), m.getLabel()));
        }

        List<Node> typeOptions = new ArrayList<>();
        typeOptions.add(option(attrs().value(""), "Type: Any"));
        for (EmploymentType t : EmploymentType.values()) {
            typeOptions.add(option(attrs().value(t.name()).selected(t == f.employmentType()), t.getLabel()));
        }

        List<Node> expOptions = new ArrayList<>();
        expOptions.add(option(attrs().value(""), "Level: Any"));
        for (ExperienceLevel e : ExperienceLevel.values()) {
            expOptions.add(option(attrs().value(e.name()).selected(e == f.experienceLevel()), e.getLabel()));
        }

        boolean hasFilters = (f.q() != null && !f.q().isBlank())
                || (f.location() != null && !f.location().isBlank())
                || (f.category() != null && !f.category().isBlank())
                || f.workMode() != null || f.employmentType() != null || f.experienceLevel() != null
                || (f.source() != null && !"all".equals(f.source()));

        Node filterBar = form(attrs().cls("filter-bar").action("/jobs").method("get"),
                div(attrs().cls("filter-bar-top"),
                        label(attrs().cls("search-field").style("border:1px solid var(--border); border-radius:var(--radius-xs); background:var(--bg);"),
                                JavaHireIcons.search(),
                                input(attrs().type("text").name("q").value(f.q()).placeholder("Search role, skill, or company...").ariaLabel("Keyword"))),
                        label(attrs().cls("search-field").style("border:1px solid var(--border); border-radius:var(--radius-xs); background:var(--bg);"),
                                JavaHireIcons.pin(),
                                input(attrs().type("text").name("location").value(f.location()).placeholder("City or Remote").ariaLabel("Location"))),
                        button(attrs().cls("btn btn-ink").type("submit"), "Apply filters")
                ),
                div(attrs().cls("filter-bar-selects"),
                        select(attrs().cls("filter-select").name("category").ariaLabel("Category"), catOptions),
                        select(attrs().cls("filter-select").name("workMode").ariaLabel("Work mode"), modeOptions),
                        select(attrs().cls("filter-select").name("employmentType").ariaLabel("Employment type"), typeOptions),
                        select(attrs().cls("filter-select").name("experienceLevel").ariaLabel("Experience"), expOptions),
                        select(attrs().cls("filter-select").name("source").ariaLabel("Source"),
                                option(attrs().value("all").selected(f.source() == null || "all".equals(f.source())), "Source: All"),
                                option(attrs().value("direct").selected("direct".equals(f.source())), "Direct only"),
                                option(attrs().value("external").selected("external".equals(f.source())), "Live feeds only")),
                        select(attrs().cls("filter-select").name("sort").ariaLabel("Sort"),
                                option(attrs().value("newest").selected(f.sort() == null || "newest".equals(f.sort())), "Sort: Newest"),
                                option(attrs().value("salary_high").selected("salary_high".equals(f.sort())), "Salary: High"),
                                option(attrs().value("salary_low").selected("salary_low".equals(f.sort())), "Salary: Low"),
                                option(attrs().value("popular").selected("popular".equals(f.sort())), "Most viewed"))
                )
        );

        Node results = jobsPage.isEmpty()
                ? div(attrs().cls("empty-state"),
                        h3("No matching roles found"),
                        p(attrs().cls("small muted"), "Try widening your keywords or resetting active filters."),
                        a(attrs().cls("btn btn-ink btn-sm").href("/jobs"), "Clear all filters"))
                : fragment(
                        div(attrs().cls("job-ledger"),
                                jobsPage.getContent().stream()
                                        .map(j -> jobRow(j, savedIds.contains(j.getId())))
                                        .toList()),
                        pagination(jobsPage, f)
                );

        Node body = fragment(
                section(attrs().cls("page-header"),
                        div(attrs().cls("container page-header-inner"),
                                div(
                                        h1("Open Roles"),
                                        p(attrs().cls("tabular"),
                                                strong(Long.toString(jobsPage.getTotalElements())),
                                                text(" live opportunities across every discipline"))
                                ),
                                iff(hasFilters, a(attrs().cls("btn btn-outline btn-sm").href("/jobs"), "Reset filters"))
                        )
                ),
                main(attrs().cls("section-tight"),
                        div(attrs().cls("container"),
                                filterBar,
                                results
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
                iff(p.hasPrevious(), a(attrs().cls("btn btn-outline btn-sm").href(base + "&page=" + (p.getNumber() - 1)), "← Prev")),
                span(attrs().cls("mono small muted tabular"), text((p.getNumber() + 1) + " / " + p.getTotalPages())),
                iff(p.hasNext(), a(attrs().cls("btn btn-outline btn-sm").href(base + "&page=" + (p.getNumber() + 1)), "Next →"))
        );
    }

    public static String detail(PageContext ctx, Job job, User currentUser,
                                boolean saved, boolean alreadyApplied, boolean canApply) {
        Node applyBlock;
        if (job.isExternal()) {
            applyBlock = div(
                    p(attrs().cls("small muted"), text("Synced live from "), strong(job.getExternalSourceLabel()),
                            text(". Complete your application on the employer's official site.")),
                    a(attrs().cls("btn btn-teal btn-block").href(job.getApplyUrl()).target("_blank").rel("noopener noreferrer"),
                            text("Apply on Company Site"), JavaHireIcons.arrowUpRight())
            );
        } else if (alreadyApplied) {
            applyBlock = div(attrs().cls("alert alert-success").style("margin:0;"),
                    JavaHireIcons.check(),
                    span(text("Applied · "), a(attrs().href("/seeker/dashboard"), "Track status")));
        } else if (!ctx.authenticated()) {
            applyBlock = div(
                    p(attrs().cls("small muted"), "Sign in as a Job Seeker to upload your resume and track interview stages."),
                    a(attrs().cls("btn btn-ink btn-block").href("/login"), "Sign in to Apply"),
                    a(attrs().cls("btn btn-outline btn-block").style("margin-top:8px;").href("/register"), "Create free account")
            );
        } else if (ctx.hasRole("RECRUITER") || ctx.hasRole("ADMIN")) {
            applyBlock = div(
                    p(attrs().cls("small muted"), "Signed in with a hiring/admin account."),
                    a(attrs().cls("btn btn-outline btn-block").href("/recruiter/jobs/" + job.getId() + "/applicants"), "Manage Applicants")
            );
        } else if (canApply) {
            applyBlock = form(attrs().action("/jobs/" + job.getId() + "/apply").method("post").enctype("multipart/form-data"),
                    csrfInput(ctx.csrf()),
                    iff(currentUser != null && currentUser.getDefaultResumeName() != null,
                            div(attrs().cls("form-group"),
                                    label(attrs().style("display:flex; align-items:flex-start; gap:8px; cursor:pointer; font-size:0.84rem;"),
                                            input(attrs().type("checkbox").name("useDefaultResume").value("true").checked(true)),
                                            span(text("Use saved resume: "), strong(currentUser == null ? "" : currentUser.getDefaultResumeName()))))),
                    div(attrs().cls("form-group"),
                            div(attrs().cls("file-drop"),
                                    div(attrs().cls("xs").style("font-weight:600;"), text("Resume (PDF, DOC, DOCX · max 5 MB)")),
                                    input(attrs().type("file").name("resume").accept(".pdf,.doc,.docx")))),
                    div(attrs().cls("form-group"),
                            label(attrs().cls("form-label").forId("coverLetter"), "Cover note (optional)"),
                            textarea(attrs().cls("form-control").id("coverLetter").name("coverLetter").rows(4)
                                    .placeholder("Briefly highlight relevant work or outcomes..."), "")),
                    button(attrs().cls("btn btn-teal btn-block").type("submit"), "Submit Application")
            );
        } else {
            applyBlock = p(attrs().cls("small muted"), "This position is no longer accepting applications.");
        }

        Node companyCard = job.isExternal()
                ? section(attrs().cls("card").style("padding:20px;"),
                        div(attrs().cls("spec-label"), text("Source")),
                        h3(attrs().style("margin-bottom:4px;"), job.getDisplayCompanyName()),
                        p(attrs().cls("small muted").style("margin:0;"),
                                "Aggregated via " + job.getExternalSourceLabel() + " by JavaHire's Java 25 Virtual Thread scheduler."))
                : section(attrs().cls("card").style("padding:20px;"),
                        div(attrs().cls("spec-label"), text("About the company")),
                        h3(attrs().style("margin-bottom:4px;"), job.getCompany().getName()),
                        div(attrs().cls("xs muted").style("margin-bottom:10px;"),
                                text(job.getCompany().getIndustry() + (job.getCompany().getSizeBand() != null ? " · " + job.getCompany().getSizeBand() + " people" : ""))),
                        p(attrs().cls("small muted"), job.getCompany().getDescription() != null ? job.getCompany().getDescription() : "Verified employer on JavaHire."),
                        iff(job.getCompany().getWebsite() != null,
                                a(attrs().cls("btn btn-outline btn-sm").href(job.getCompany().getWebsite()).target("_blank").rel("noopener noreferrer"),
                                        text("Website"), JavaHireIcons.arrowUpRight())));

        Node body = fragment(
                section(attrs().cls("page-header"),
                        div(attrs().cls("container"),
                                a(attrs().cls("small muted").href("/jobs").style("display:inline-flex; align-items:center; gap:4px; margin-bottom:14px;"),
                                        JavaHireIcons.chevronLeft(), text("All open roles")),
                                div(attrs().cls("page-header-inner"),
                                        div(attrs().cls("company-row"),
                                                monogram(job.getDisplayCompanyName(), job.getDisplayCompanyInitials(), "monogram-lg"),
                                                div(
                                                        h1(job.getTitle()),
                                                        div(attrs().cls("job-meta"),
                                                                span(strong(job.getDisplayCompanyName())),
                                                                job.isExternal()
                                                                        ? span(attrs().cls("badge badge-external"), job.getExternalSourceLabel())
                                                                        : iff(job.getCompany().isVerified(), span(attrs().cls("badge badge-verified"), "Direct")),
                                                                span(JavaHireIcons.pin(), text(job.getLocation())),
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
                                                                button(attrs().cls("btn btn-outline btn-sm").type("submit"), saved ? "Saved" : "Save role")))
                                        )
                                )
                        )
                ),
                main(attrs().cls("section-tight"),
                        div(attrs().cls("container detail-layout"),
                                article(attrs().cls("detail-sheet"),
                                        div(attrs().cls("detail-specs"),
                                                div(div(attrs().cls("spec-label"), text("Compensation")), div(attrs().cls("spec-val mono tabular"), text(job.getSalaryDisplay()))),
                                                div(div(attrs().cls("spec-label"), text("Experience")), div(attrs().cls("spec-val"), text(job.getExperienceLevel().getLabel()))),
                                                div(div(attrs().cls("spec-label"), text("Discipline")), div(attrs().cls("spec-val"), text(job.getCategory())))
                                        ),
                                        h3("Role overview"),
                                        p(attrs().cls("prose-block"), job.getDescription()),
                                        optionalSection("Responsibilities", job.getResponsibilities()),
                                        optionalSection("Requirements", job.getRequirements()),
                                        optionalSection("Benefits", job.getBenefits()),
                                        div(attrs().style("margin-top:26px; padding-top:18px; border-top:1px solid var(--border);"),
                                                div(attrs().cls("spec-label").style("margin-bottom:8px;"), text("Skills & tags")),
                                                div(attrs().cls("tag-row"), job.getSkillList().stream().map(s -> (Node) span(attrs().cls("tag"), s)).toList()))
                                ),
                                aside(attrs().style("display:grid; gap:14px; position:sticky; top:calc(var(--header-h) + 20px);"),
                                        section(attrs().cls("card").style("padding:22px;"),
                                                h3(attrs().style("margin-bottom:8px;"), "Apply"),
                                                applyBlock,
                                                div(attrs().cls("mono xs faint").style("margin-top:14px; padding-top:12px; border-top:1px solid var(--border); display:flex; justify-content:space-between;"),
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

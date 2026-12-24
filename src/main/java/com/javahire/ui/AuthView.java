package com.javahire.ui;

import com.javahire.domain.Role;
import com.javahire.dto.PortalDtos.RegisterRequest;
import com.javahire.ui.Html.Node;
import com.javahire.ui.LayoutView.PageContext;
import org.springframework.validation.BindingResult;

import static com.javahire.ui.Html.*;
import static com.javahire.ui.LayoutView.*;

public final class AuthView {

    private AuthView() {}

    public static String login(PageContext ctx, boolean loginError, boolean registered, boolean seedEnabled) {
        Node demoBlock = iff(seedEnabled, div(attrs().cls("demo-list"),
                div(attrs().cls("spec-label"), text("Quick demo sign-in")),
                demoRow(ctx, "Job Seeker", "alex.dev@javahire.dev", "Seeker@123"),
                demoRow(ctx, "Recruiter", "recruiter@cloudscale.dev", "Recruiter@123"),
                demoRow(ctx, "Administrator", "admin@javahire.dev", "Admin@123")
        ));

        Node body = main(
                div(attrs().cls("auth-split"),
                        aside(attrs().cls("auth-panel-dark"),
                                div(
                                        div(attrs().cls("mono xs").style("color:#5EEAD4; letter-spacing:0.08em; text-transform:uppercase; margin-bottom:14px;"), text("JavaHire Platform")),
                                        h2("One hiring desk. Every craft. Pure Java."),
                                        p("Track applications, schedule interviews, moderate postings, and inspect live JVM 25 runtime telemetry."),
                                        tag("ul", attrs().cls("auth-points"),
                                                li(JavaHireIcons.check(), text("Live jobs synced across all categories")),
                                                li(JavaHireIcons.check(), text("Hardened PDF/DOC/DOCX resume uploads")),
                                                li(JavaHireIcons.check(), text("OpenAPI 3.1 REST API & RBAC"))
                                        )
                                ),
                                div(attrs().cls("mono xs").style("color:#71717A; margin-top:28px;"),
                                        text("Java 25 LTS · Spring Boot 4 · Neon Postgres"))
                        ),
                        section(attrs().cls("auth-panel-form"),
                                h1(attrs().style("font-size:1.55rem; margin-bottom:4px;"), "Sign in"),
                                p(attrs().cls("small muted").style("margin-bottom:20px;"),
                                        "Continue to your candidate, recruiter, or admin workspace."),
                                iff(loginError, div(attrs().cls("alert alert-error").role("alert"),
                                        span("Invalid email or password, or account is suspended."))),
                                iff(registered, div(attrs().cls("alert alert-info").role("status"),
                                        span("Account created. Sign in below."))),
                                form(attrs().action("/login").method("post"),
                                        csrfInput(ctx.csrf()),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("username"), "Email"),
                                                input(attrs().cls("form-control").id("username").name("username").type("email")
                                                        .autocomplete("email").required().placeholder("you@company.com"))),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("password"), "Password"),
                                                input(attrs().cls("form-control").id("password").name("password").type("password")
                                                        .autocomplete("current-password").required().placeholder("••••••••"))),
                                        button(attrs().cls("btn btn-ink btn-block").type("submit"), "Sign in")
                                ),
                                demoBlock,
                                p(attrs().cls("small muted").style("margin-top:18px; margin-bottom:0; text-align:center;"),
                                        text("No account yet? "), a(attrs().style("font-weight:600;").href("/register"), "Create one"))
                        )
                )
        );
        return page(ctx, body);
    }

    private static Node demoRow(PageContext ctx, String label, String email, String pass) {
        return div(attrs().cls("demo-row"),
                div(strong(label), span(attrs().cls("mono xs muted").style("margin-left:8px;"), email)),
                form(attrs().cls("inline-form").action("/login").method("post"),
                        csrfInput(ctx.csrf()),
                        input(attrs().type("hidden").name("username").value(email)),
                        input(attrs().type("hidden").name("password").value(pass)),
                        button(attrs().cls("btn btn-outline btn-sm").style("min-height:30px; padding:3px 10px; font-size:0.76rem;").type("submit"), "Enter"))
        );
    }

    public static String register(PageContext ctx, RegisterRequest formData, BindingResult errors) {
        Role selected = formData.role() == null ? Role.SEEKER : formData.role();
        Node body = main(
                div(attrs().cls("auth-split"),
                        aside(attrs().cls("auth-panel-dark"),
                                div(
                                        div(attrs().cls("mono xs").style("color:#5EEAD4; letter-spacing:0.08em; text-transform:uppercase; margin-bottom:14px;"), text("Join JavaHire")),
                                        h2("Built for candidates and hiring teams."),
                                        p("Pick your role to apply with validated resumes or publish open jobs directly to the live board."),
                                        tag("ul", attrs().cls("auth-points"),
                                                li(JavaHireIcons.check(), text("Free candidate profile & saved jobs")),
                                                li(JavaHireIcons.check(), text("Structured recruiter hiring pipeline")),
                                                li(JavaHireIcons.check(), text("BCrypt(12) & CSRF-protected auth"))
                                        )
                                ),
                                div(attrs().cls("mono xs").style("color:#71717A; margin-top:28px;"),
                                        text("Pure Java 25 · Zero client JavaScript"))
                        ),
                        section(attrs().cls("auth-panel-form"),
                                h1(attrs().style("font-size:1.55rem; margin-bottom:4px;"), "Create account"),
                                p(attrs().cls("small muted").style("margin-bottom:20px;"),
                                        "Start applying or hiring in under a minute."),
                                form(attrs().action("/register").method("post"),
                                        csrfInput(ctx.csrf()),
                                        div(attrs().cls("form-group"),
                                                span(attrs().cls("form-label"), "Account type"),
                                                div(attrs().cls("form-row"),
                                                        label(attrs().cls("role-choice"),
                                                                input(attrs().type("radio").name("role").value("SEEKER").checked(selected == Role.SEEKER)),
                                                                span(strong("Job Seeker"), br(), span(attrs().cls("xs muted"), "Apply & track"))),
                                                        label(attrs().cls("role-choice"),
                                                                input(attrs().type("radio").name("role").value("RECRUITER").checked(selected == Role.RECRUITER)),
                                                                span(strong("Recruiter"), br(), span(attrs().cls("xs muted"), "Post & hire")))
                                                )),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("fullName"), "Full name"),
                                                input(attrs().cls("form-control").id("fullName").name("fullName")
                                                        .value(formData.fullName()).required().maxlength(120).placeholder("Jane Doe")),
                                                fieldError(errors, "fullName")),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("email"), "Email"),
                                                input(attrs().cls("form-control").id("email").name("email").type("email")
                                                        .value(formData.email()).required().maxlength(180).placeholder("jane@example.com")),
                                                fieldError(errors, "email")),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("password"), "Password (8+ chars)"),
                                                input(attrs().cls("form-control").id("password").name("password").type("password")
                                                        .required().minlength(8).placeholder("Minimum 8 characters")),
                                                fieldError(errors, "password")),
                                        div(attrs().cls("recruiter-only"),
                                                div(attrs().cls("form-row"),
                                                        div(attrs().cls("form-group"),
                                                                label(attrs().cls("form-label").forId("companyName"), "Company name"),
                                                                input(attrs().cls("form-control").id("companyName").name("companyName")
                                                                        .value(formData.companyName()).placeholder("Acme Studio"))),
                                                        div(attrs().cls("form-group"),
                                                                label(attrs().cls("form-label").forId("companyIndustry"), "Industry"),
                                                                input(attrs().cls("form-control").id("companyIndustry").name("companyIndustry")
                                                                        .value(formData.companyIndustry()).placeholder("Software / Design")))
                                                )),
                                        button(attrs().cls("btn btn-teal btn-block").type("submit"), "Create account")
                                ),
                                p(attrs().cls("small muted").style("margin-top:18px; margin-bottom:0; text-align:center;"),
                                        text("Already registered? "), a(attrs().style("font-weight:600;").href("/login"), "Sign in"))
                        )
                )
        );
        return page(ctx, body);
    }

    static Node fieldError(BindingResult errors, String field) {
        if (errors == null || !errors.hasFieldErrors(field)) return empty();
        var fe = errors.getFieldError(field);
        return fe == null ? empty() : div(attrs().cls("form-error"), text(fe.getDefaultMessage()));
    }
}

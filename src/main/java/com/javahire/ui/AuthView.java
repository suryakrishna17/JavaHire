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
        Node demoBox = iff(seedEnabled, aside(attrs().cls("demo-creds"),
                h3(attrs().style("margin-bottom:6px;"), "Instant Demo Accounts"),
                p(attrs().cls("small").style("margin-bottom:12px;"),
                        "One-click sign-in with zero JavaScript (disable in production with APP_SEED_DEMO_DATA=false)."),
                demoRow(ctx, "Job Seeker", "alex.dev@javahire.dev", "Seeker@123"),
                demoRow(ctx, "Recruiter", "recruiter@cloudscale.dev", "Recruiter@123"),
                demoRow(ctx, "Administrator", "admin@javahire.dev", "Admin@123")
        ));

        Node body = main(
                div(attrs().cls("auth-wrap"),
                        section(attrs().cls("card").style("padding:28px;"),
                                h1(attrs().style("font-size:1.65rem; margin-bottom:6px;"), "Welcome back"),
                                p(attrs().cls("small").style("margin-bottom:20px;"),
                                        "Sign in to your JavaHire seeker, recruiter, or administrator account."),
                                iff(loginError, div(attrs().cls("alert alert-error").role("alert"),
                                        span("Invalid email or password, or your account is disabled."))),
                                iff(registered, div(attrs().cls("alert alert-info").role("status"),
                                        span("Account created successfully. Please sign in below."))),
                                form(attrs().action("/login").method("post"),
                                        csrfInput(ctx.csrf()),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("username"), "Email address"),
                                                input(attrs().cls("form-control").id("username").name("username").type("email")
                                                        .autocomplete("email").required().placeholder("you@company.com"))
                                        ),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("password"), "Password"),
                                                input(attrs().cls("form-control").id("password").name("password").type("password")
                                                        .autocomplete("current-password").required().placeholder("••••••••"))
                                        ),
                                        button(attrs().cls("btn btn-primary btn-block").type("submit"), "Sign In")
                                ),
                                p(attrs().cls("small muted").style("margin-top:18px; margin-bottom:0; text-align:center;"),
                                        text("New to JavaHire? "),
                                        a(attrs().href("/register"), "Create a free account"))
                        ),
                        demoBox
                )
        );
        return page(ctx, body);
    }

    private static Node demoRow(PageContext ctx, String label, String email, String pass) {
        return div(attrs().cls("demo-account"),
                div(
                        div(strong(label)),
                        div(attrs().cls("mono small muted"), text(email))
                ),
                form(attrs().cls("inline-form").action("/login").method("post"),
                        csrfInput(ctx.csrf()),
                        input(attrs().type("hidden").name("username").value(email)),
                        input(attrs().type("hidden").name("password").value(pass)),
                        button(attrs().cls("btn btn-outline btn-sm").type("submit"), "Try")
                )
        );
    }

    public static String register(PageContext ctx, RegisterRequest formData, BindingResult errors) {
        Role selected = formData.role() == null ? Role.SEEKER : formData.role();
        Node body = main(
                div(attrs().style("max-width:560px; margin:40px auto; padding:0 20px;"),
                        section(attrs().cls("card").style("padding:28px;"),
                                h1(attrs().style("font-size:1.65rem; margin-bottom:6px;"), "Create your JavaHire account"),
                                p(attrs().cls("small").style("margin-bottom:20px;"),
                                        "Join as a candidate applying to roles or a recruiter hiring talent."),
                                form(attrs().action("/register").method("post"),
                                        csrfInput(ctx.csrf()),
                                        div(attrs().cls("form-group"),
                                                span(attrs().cls("form-label"), "I am joining as a"),
                                                div(attrs().cls("form-row"),
                                                        label(attrs().cls("card").style("padding:12px; display:flex; align-items:center; gap:8px; cursor:pointer;"),
                                                                input(attrs().type("radio").name("role").value("SEEKER").checked(selected == Role.SEEKER)),
                                                                span(strong("Job Seeker"), br(), span(attrs().cls("small muted"), "Apply & track roles"))
                                                        ),
                                                        label(attrs().cls("card").style("padding:12px; display:flex; align-items:center; gap:8px; cursor:pointer;"),
                                                                input(attrs().type("radio").name("role").value("RECRUITER").checked(selected == Role.RECRUITER)),
                                                                span(strong("Recruiter"), br(), span(attrs().cls("small muted"), "Post jobs & hire"))
                                                        )
                                                )
                                        ),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("fullName"), "Full name"),
                                                input(attrs().cls("form-control").id("fullName").name("fullName")
                                                        .value(formData.fullName()).required().maxlength(120).placeholder("Jane Doe")),
                                                fieldError(errors, "fullName")
                                        ),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("email"), "Work or personal email"),
                                                input(attrs().cls("form-control").id("email").name("email").type("email")
                                                        .value(formData.email()).required().maxlength(180).placeholder("jane@example.com")),
                                                fieldError(errors, "email")
                                        ),
                                        div(attrs().cls("form-group"),
                                                label(attrs().cls("form-label").forId("password"), "Password (minimum 8 characters)"),
                                                input(attrs().cls("form-control").id("password").name("password").type("password")
                                                        .required().minlength(8).placeholder("At least 8 characters")),
                                                fieldError(errors, "password")
                                        ),
                                        div(attrs().cls("recruiter-only"),
                                                div(attrs().cls("form-row"),
                                                        div(attrs().cls("form-group"),
                                                                label(attrs().cls("form-label").forId("companyName"), "Company name"),
                                                                input(attrs().cls("form-control").id("companyName").name("companyName")
                                                                        .value(formData.companyName()).placeholder("Acme Cloud"))
                                                        ),
                                                        div(attrs().cls("form-group"),
                                                                label(attrs().cls("form-label").forId("companyIndustry"), "Industry"),
                                                                input(attrs().cls("form-control").id("companyIndustry").name("companyIndustry")
                                                                        .value(formData.companyIndustry()).placeholder("Software & Cloud"))
                                                        )
                                                )
                                        ),
                                        button(attrs().cls("btn btn-cta btn-block").type("submit"), "Create Account")
                                ),
                                p(attrs().cls("small muted").style("margin-top:18px; margin-bottom:0; text-align:center;"),
                                        text("Already have an account? "),
                                        a(attrs().href("/login"), "Sign in"))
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

package com.javahire.web;

import com.javahire.domain.Role;
import com.javahire.dto.PortalDtos.RegisterRequest;
import com.javahire.service.ResourceException;
import com.javahire.service.UserService;
import com.javahire.ui.AuthView;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;
    private final boolean demoQuickLogin;

    public AuthController(UserService userService,
                          @Value("${app.demo-quick-login:false}") boolean demoQuickLogin) {
        this.userService = userService;
        this.demoQuickLogin = demoQuickLogin;
    }

    @GetMapping("/login")
    public ResponseEntity<String> login(@RequestParam(required = false) String error,
                                        @RequestParam(required = false) String registered,
                                        HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        var ctx = WebSupport.ctx("Sign In", req, auth, csrf);
        return WebSupport.html(AuthView.login(ctx, error != null, registered != null, demoQuickLogin));
    }

    @GetMapping("/register")
    public ResponseEntity<String> registerForm(HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        var ctx = WebSupport.ctx("Create Account", req, auth, csrf);
        return WebSupport.html(AuthView.register(ctx, new RegisterRequest("", "", "", Role.SEEKER, "", ""), null));
    }

    @PostMapping("/register")
    public Object registerSubmit(@Valid @ModelAttribute("form") RegisterRequest form,
                                 BindingResult bindingResult,
                                 Authentication auth,
                                 CsrfToken csrf,
                                 RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            var ctx = WebSupport.ctxWithError("Create Account", auth, csrf, "Please fix the highlighted fields.");
            return WebSupport.html(AuthView.register(ctx, form, bindingResult));
        }
        try {
            userService.register(form);
            ra.addFlashAttribute("success", "Account created! Sign in to access your dashboard.");
            return "redirect:/login?registered";
        } catch (ResourceException ex) {
            var ctx = WebSupport.ctxWithError("Create Account", auth, csrf, ex.getMessage());
            return WebSupport.html(AuthView.register(ctx, form, null));
        }
    }
}

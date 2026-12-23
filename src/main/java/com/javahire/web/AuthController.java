package com.javahire.web;

import com.javahire.domain.Role;
import com.javahire.dto.PortalDtos.RegisterRequest;
import com.javahire.service.ResourceException;
import com.javahire.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterRequest("", "", "", Role.SEEKER, "", ""));
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerSubmit(@Valid @ModelAttribute("form") RegisterRequest form,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        try {
            userService.register(form);
            ra.addFlashAttribute("success", "Account created! Sign in to access your dashboard.");
            return "redirect:/login?registered";
        } catch (ResourceException ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth/register";
        }
    }
}

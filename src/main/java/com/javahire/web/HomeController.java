package com.javahire.web;

import com.javahire.domain.User;
import com.javahire.service.AnalyticsService;
import com.javahire.service.JobService;
import com.javahire.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final JobService jobService;
    private final AnalyticsService analyticsService;
    private final UserService userService;

    public HomeController(JobService jobService, AnalyticsService analyticsService, UserService userService) {
        this.jobService = jobService;
        this.analyticsService = analyticsService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("featuredJobs", jobService.findFeaturedJobs());
        model.addAttribute("stats", analyticsService.getPortalStats());
        model.addAttribute("categories", jobService.findCategories());
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboardRouter(Authentication auth) {
        if (auth == null) return "redirect:/login";
        User user = userService.getByEmail(auth.getName());
        return switch (user.getRole()) {
            case ADMIN -> "redirect:/admin/dashboard";
            case RECRUITER -> "redirect:/recruiter/dashboard";
            case SEEKER -> "redirect:/seeker/dashboard";
        };
    }
}

package com.javahire.web;

import com.javahire.domain.JobStatus;
import com.javahire.domain.User;
import com.javahire.repository.AuditLogRepository;
import com.javahire.service.AnalyticsService;
import com.javahire.service.ExternalJobSyncService;
import com.javahire.service.JobService;
import com.javahire.service.ResourceException;
import com.javahire.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AnalyticsService analyticsService;
    private final JobService jobService;
    private final UserService userService;
    private final AuditLogRepository auditLogRepository;
    private final ExternalJobSyncService externalJobSyncService;

    public AdminController(AnalyticsService analyticsService,
                           JobService jobService,
                           UserService userService,
                           AuditLogRepository auditLogRepository,
                           ExternalJobSyncService externalJobSyncService) {
        this.analyticsService = analyticsService;
        this.jobService = jobService;
        this.userService = userService;
        this.auditLogRepository = auditLogRepository;
        this.externalJobSyncService = externalJobSyncService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", analyticsService.getPortalStats());
        model.addAttribute("runtime", analyticsService.getRuntimeSnapshot());
        model.addAttribute("recentAudit", auditLogRepository.findTop100ByOrderByCreatedAtDesc().stream().limit(8).toList());
        return "admin/dashboard";
    }

    @GetMapping("/jobs")
    public String moderationQueue(Model model) {
        model.addAttribute("jobs", jobService.findAllForAdmin());
        model.addAttribute("statuses", JobStatus.values());
        return "admin/jobs";
    }

    @PostMapping("/jobs/{id}/moderate")
    public String moderateJob(@PathVariable Long id,
                              @RequestParam JobStatus status,
                              @RequestParam(required = false) String note,
                              @RequestParam(required = false) Boolean featured,
                              Authentication auth,
                              RedirectAttributes ra) {
        User admin = userService.getByEmail(auth.getName());
        jobService.moderate(id, status, note, featured, admin);
        ra.addFlashAttribute("success", "Job #" + id + " updated to " + status.getLabel() + ".");
        return "redirect:/admin/jobs";
    }

    @PostMapping("/jobs/sync")
    public String syncExternalJobs(RedirectAttributes ra) {
        var result = externalJobSyncService.syncAll();
        ra.addFlashAttribute("success", result.summary());
        return "redirect:/admin/jobs";
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id,
                             @RequestParam boolean enabled,
                             Authentication auth,
                             RedirectAttributes ra) {
        try {
            userService.setEnabled(id, enabled, auth.getName());
            ra.addFlashAttribute("success", enabled ? "User account re-enabled." : "User account suspended.");
        } catch (ResourceException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/audit")
    public String auditLogs(Model model) {
        model.addAttribute("logs", auditLogRepository.findTop100ByOrderByCreatedAtDesc());
        return "admin/audit";
    }
}

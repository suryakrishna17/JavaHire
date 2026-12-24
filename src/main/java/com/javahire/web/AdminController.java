package com.javahire.web;

import com.javahire.domain.JobStatus;
import com.javahire.domain.User;
import com.javahire.repository.AuditLogRepository;
import com.javahire.service.AnalyticsService;
import com.javahire.service.ExternalJobSyncService;
import com.javahire.service.JobService;
import com.javahire.service.ResourceException;
import com.javahire.service.UserService;
import com.javahire.ui.AdminView;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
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
    public ResponseEntity<String> dashboard(HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        var ctx = WebSupport.ctx("Admin Console", req, auth, csrf);
        var recent = auditLogRepository.findTop100ByOrderByCreatedAtDesc().stream().limit(8).toList();
        return WebSupport.html(AdminView.dashboard(ctx, analyticsService.getPortalStats(), analyticsService.getRuntimeSnapshot(), recent));
    }

    @GetMapping("/jobs")
    public ResponseEntity<String> moderationQueue(HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        var ctx = WebSupport.ctx("Job Moderation", req, auth, csrf);
        return WebSupport.html(AdminView.jobs(ctx, jobService.findAllForAdmin()));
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
        ra.addFlashAttribute("success", externalJobSyncService.syncAll().summary());
        return "redirect:/admin/jobs";
    }

    @GetMapping("/users")
    public ResponseEntity<String> users(HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        var ctx = WebSupport.ctx("User Management", req, auth, csrf);
        return WebSupport.html(AdminView.users(ctx, userService.findAll()));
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
    public ResponseEntity<String> auditLogs(HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        var ctx = WebSupport.ctx("Audit Logs", req, auth, csrf);
        return WebSupport.html(AdminView.audit(ctx, auditLogRepository.findTop100ByOrderByCreatedAtDesc()));
    }
}

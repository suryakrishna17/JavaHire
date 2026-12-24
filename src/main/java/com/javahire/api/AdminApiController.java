package com.javahire.api;

import com.javahire.domain.User;
import com.javahire.dto.PortalDtos.*;
import com.javahire.service.AnalyticsService;
import com.javahire.service.ExternalJobSyncService;
import com.javahire.service.JobService;
import com.javahire.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Administration & Runtime")
public class AdminApiController {

    private final AnalyticsService analyticsService;
    private final JobService jobService;
    private final UserService userService;
    private final ExternalJobSyncService externalJobSyncService;

    public AdminApiController(AnalyticsService analyticsService, JobService jobService,
                              UserService userService, ExternalJobSyncService externalJobSyncService) {
        this.analyticsService = analyticsService;
        this.jobService = jobService;
        this.userService = userService;
        this.externalJobSyncService = externalJobSyncService;
    }

    @GetMapping("/stats")
    @Operation(summary = "Portal-wide hiring and user analytics")
    public PortalStats stats() {
        return analyticsService.getPortalStats();
    }

    @GetMapping("/runtime")
    @Operation(summary = "Live JVM 25, Spring Boot, Virtual Threads, and database telemetry")
    public JavaRuntimeSnapshot runtime() {
        return analyticsService.getRuntimeSnapshot();
    }

    @PatchMapping("/jobs/{id}/moderate")
    @Operation(summary = "Approve, reject, close, or feature a job posting")
    public JobSummaryDto moderate(@PathVariable Long id,
                                  @Valid @RequestBody ModerationRequest request,
                                  Authentication auth) {
        User admin = userService.getByEmail(auth.getName());
        return JobSummaryDto.from(jobService.moderate(id, request.status(), request.note(), request.featured(), admin));
    }

    @PatchMapping("/users/{id}/enabled")
    @Operation(summary = "Enable or suspend a user account")
    public UserProfileDto setEnabled(@PathVariable Long id,
                                     @RequestParam boolean enabled,
                                     Authentication auth) {
        return UserProfileDto.from(userService.setEnabled(id, enabled, auth.getName()));
    }

    @PostMapping("/sync-external-jobs")
    @Operation(summary = "Sync live jobs across all categories from Remotive, Jobicy, and Arbeitnow")
    public SyncResult syncExternalJobs() {
        return externalJobSyncService.syncAll();
    }
}

package com.javahire.api;

import com.javahire.domain.User;
import com.javahire.dto.PortalDtos.ApplicationDto;
import com.javahire.dto.PortalDtos.ApplicationStageRequest;
import com.javahire.service.ApplicationService;
import com.javahire.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/applications")
@Tag(name = "Applications")
public class ApplicationApiController {

    private final ApplicationService applicationService;
    private final UserService userService;

    public ApplicationApiController(ApplicationService applicationService, UserService userService) {
        this.applicationService = applicationService;
        this.userService = userService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('SEEKER')")
    @Operation(summary = "List applications submitted by the current job seeker")
    public List<ApplicationDto> myApplications(Authentication auth) {
        User user = userService.getByEmail(auth.getName());
        return applicationService.findForApplicant(user.getId()).stream().map(ApplicationDto::from).toList();
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    @Operation(summary = "List applicants for a job owned by the recruiter")
    public List<ApplicationDto> jobApplicants(@PathVariable Long jobId, Authentication auth) {
        User actor = userService.getByEmail(auth.getName());
        return applicationService.findForJob(jobId, actor).stream().map(ApplicationDto::from).toList();
    }

    @PostMapping(value = "/job/{jobId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SEEKER')")
    @Operation(summary = "Apply to a job with a PDF/DOC/DOCX resume or saved default resume")
    public ApplicationDto apply(@PathVariable Long jobId,
                                @RequestParam(required = false) String coverLetter,
                                @RequestParam(required = false) MultipartFile resume,
                                @RequestParam(defaultValue = "false") boolean useDefaultResume,
                                Authentication auth) {
        User applicant = userService.getByEmail(auth.getName());
        return ApplicationDto.from(applicationService.apply(jobId, applicant, coverLetter, resume, useDefaultResume));
    }

    @PatchMapping("/{id}/stage")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    @Operation(summary = "Advance an application in the hiring pipeline")
    public ApplicationDto updateStage(@PathVariable Long id,
                                      @Valid @RequestBody ApplicationStageRequest request,
                                      Authentication auth) {
        User actor = userService.getByEmail(auth.getName());
        return ApplicationDto.from(applicationService.updateStage(
                id, request.status(), request.notes(), request.interviewAt(), actor));
    }

    @PostMapping("/{id}/withdraw")
    @PreAuthorize("hasRole('SEEKER')")
    @Operation(summary = "Withdraw an application")
    public ApplicationDto withdraw(@PathVariable Long id, Authentication auth) {
        User applicant = userService.getByEmail(auth.getName());
        return ApplicationDto.from(applicationService.withdraw(id, applicant));
    }
}

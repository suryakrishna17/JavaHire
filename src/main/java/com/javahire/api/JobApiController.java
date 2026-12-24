package com.javahire.api;

import com.javahire.domain.*;
import com.javahire.dto.PortalDtos.*;
import com.javahire.service.JobService;
import com.javahire.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/jobs")
@Tag(name = "Jobs")
public class JobApiController {

    private final JobService jobService;
    private final UserService userService;

    public JobApiController(JobService jobService, UserService userService) {
        this.jobService = jobService;
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "Search and filter open jobs with pagination")
    public PageResponse<JobSummaryDto> search(@RequestParam(required = false) String q,
                                              @RequestParam(required = false) String category,
                                              @RequestParam(required = false) String location,
                                              @RequestParam(required = false) WorkMode workMode,
                                              @RequestParam(required = false) EmploymentType employmentType,
                                              @RequestParam(required = false) ExperienceLevel experienceLevel,
                                              @RequestParam(required = false) Integer minSalary,
                                              @RequestParam(defaultValue = "newest") String sort,
                                              @RequestParam(defaultValue = "all") String source,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "12") int size) {
        JobSearchFilter filter = new JobSearchFilter(q, category, location, workMode, employmentType, experienceLevel, minSalary, sort, source);
        Page<Job> result = jobService.searchPublicJobs(filter, page, size);
        return new PageResponse<>(
                result.getContent().stream().map(JobSummaryDto::from).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get full job posting details")
    public JobDetailDto getById(@PathVariable Long id, Authentication auth) {
        User viewer = auth != null ? userService.getByEmail(auth.getName()) : null;
        return JobDetailDto.from(jobService.viewJob(id, viewer));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    @Operation(summary = "Create a new job posting (Recruiter or Admin)")
    public JobDetailDto create(@Valid @RequestBody JobWriteRequest request, Authentication auth) {
        User actor = userService.getByEmail(auth.getName());
        return JobDetailDto.from(jobService.create(actor, request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    @Operation(summary = "Update an existing job posting (Owner or Admin)")
    public JobDetailDto update(@PathVariable Long id, @Valid @RequestBody JobWriteRequest request, Authentication auth) {
        User actor = userService.getByEmail(auth.getName());
        return JobDetailDto.from(jobService.update(id, actor, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    @Operation(summary = "Delete a job posting (Owner or Admin)")
    public void delete(@PathVariable Long id, Authentication auth) {
        User actor = userService.getByEmail(auth.getName());
        jobService.delete(id, actor);
    }
}

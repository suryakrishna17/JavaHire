package com.javahire.web;

import com.javahire.domain.*;
import com.javahire.dto.PortalDtos.JobWriteRequest;
import com.javahire.service.ApplicationService;
import com.javahire.service.JobService;
import com.javahire.service.ResourceException;
import com.javahire.service.UserService;
import com.javahire.ui.RecruiterView;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/recruiter")
public class RecruiterController {

    private final UserService userService;
    private final JobService jobService;
    private final ApplicationService applicationService;

    public RecruiterController(UserService userService, JobService jobService, ApplicationService applicationService) {
        this.userService = userService;
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<String> dashboard(HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        User user = userService.getByEmail(auth.getName());
        Company company = userService.getOrCreateCompany(user);
        List<Job> jobs = jobService.findForRecruiter(user);
        Map<Long, Integer> appCounts = new HashMap<>();
        int totalApplicants = 0;
        for (Job j : jobs) {
            int count = applicationService.findForJob(j.getId(), user).size();
            appCounts.put(j.getId(), count);
            totalApplicants += count;
        }
        long openCount = jobs.stream().filter(j -> j.getStatus() == JobStatus.OPEN).count();
        long pendingCount = jobs.stream().filter(j -> j.getStatus() == JobStatus.PENDING_APPROVAL).count();
        var ctx = WebSupport.ctx("Recruiter Dashboard", req, auth, csrf);
        return WebSupport.html(RecruiterView.dashboard(ctx, company, jobs, appCounts, openCount, pendingCount, totalApplicants));
    }

    @GetMapping("/jobs/new")
    public ResponseEntity<String> newJobForm(HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        JobWriteRequest empty = new JobWriteRequest(
                "", "Software Engineering", "Remote",
                WorkMode.REMOTE, EmploymentType.FULL_TIME, ExperienceLevel.MID,
                null, null, "USD", "", "", "", "", "", "", LocalDate.now().plusDays(45)
        );
        var ctx = WebSupport.ctx("Post a New Job", req, auth, csrf);
        return WebSupport.html(RecruiterView.jobForm(ctx, empty, null, "Post a New Job", JobService.CATEGORIES, null));
    }

    @PostMapping("/jobs")
    public Object createJob(@Valid @ModelAttribute("form") JobWriteRequest form,
                            BindingResult bindingResult,
                            Authentication auth,
                            CsrfToken csrf,
                            RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            var ctx = WebSupport.ctxWithError("Post a New Job", auth, csrf, "Please fix the highlighted fields.");
            return WebSupport.html(RecruiterView.jobForm(ctx, form, null, "Post a New Job", JobService.CATEGORIES, bindingResult));
        }
        try {
            User actor = userService.getByEmail(auth.getName());
            Job created = jobService.create(actor, form);
            ra.addFlashAttribute("success", created.getStatus() == JobStatus.OPEN
                    ? "Job published and live on JavaHire!"
                    : "Job submitted and queued for administrator review.");
            return "redirect:/recruiter/dashboard";
        } catch (ResourceException ex) {
            var ctx = WebSupport.ctxWithError("Post a New Job", auth, csrf, ex.getMessage());
            return WebSupport.html(RecruiterView.jobForm(ctx, form, null, "Post a New Job", JobService.CATEGORIES, null));
        }
    }

    @GetMapping("/jobs/{id}/edit")
    public ResponseEntity<String> editJobForm(@PathVariable Long id, HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        User actor = userService.getByEmail(auth.getName());
        Job j = jobService.getOwnedOrAdmin(id, actor);
        JobWriteRequest form = new JobWriteRequest(
                j.getTitle(), j.getCategory(), j.getLocation(), j.getWorkMode(),
                j.getEmploymentType(), j.getExperienceLevel(), j.getSalaryMin(), j.getSalaryMax(),
                j.getCurrency(), j.getSkills(), j.getSummary(), j.getDescription(),
                j.getResponsibilities(), j.getRequirements(), j.getBenefits(), j.getExpiresAt()
        );
        var ctx = WebSupport.ctx("Edit Job Posting", req, auth, csrf);
        return WebSupport.html(RecruiterView.jobForm(ctx, form, id, "Edit Job Posting", JobService.CATEGORIES, null));
    }

    @PostMapping("/jobs/{id}")
    public Object updateJob(@PathVariable Long id,
                            @Valid @ModelAttribute("form") JobWriteRequest form,
                            BindingResult bindingResult,
                            Authentication auth,
                            CsrfToken csrf,
                            RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            var ctx = WebSupport.ctxWithError("Edit Job Posting", auth, csrf, "Please fix the highlighted fields.");
            return WebSupport.html(RecruiterView.jobForm(ctx, form, id, "Edit Job Posting", JobService.CATEGORIES, bindingResult));
        }
        try {
            User actor = userService.getByEmail(auth.getName());
            jobService.update(id, actor, form);
            ra.addFlashAttribute("success", "Job updated successfully.");
            return "redirect:/recruiter/dashboard";
        } catch (ResourceException ex) {
            var ctx = WebSupport.ctxWithError("Edit Job Posting", auth, csrf, ex.getMessage());
            return WebSupport.html(RecruiterView.jobForm(ctx, form, id, "Edit Job Posting", JobService.CATEGORIES, null));
        }
    }

    @PostMapping("/jobs/{id}/close")
    public String closeJob(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        jobService.closeByRecruiter(id, userService.getByEmail(auth.getName()));
        ra.addFlashAttribute("success", "Job posting closed.");
        return "redirect:/recruiter/dashboard";
    }

    @PostMapping("/jobs/{id}/delete")
    public String deleteJob(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        jobService.delete(id, userService.getByEmail(auth.getName()));
        ra.addFlashAttribute("success", "Job posting deleted.");
        return "redirect:/recruiter/dashboard";
    }

    @GetMapping("/jobs/{id}/applicants")
    public ResponseEntity<String> viewApplicants(@PathVariable Long id, HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        User actor = userService.getByEmail(auth.getName());
        Job job = jobService.getOwnedOrAdmin(id, actor);
        List<JobApplication> applications = applicationService.findForJob(id, actor);
        var ctx = WebSupport.ctx("Applicants Pipeline", req, auth, csrf);
        return WebSupport.html(RecruiterView.applicants(ctx, job, applications));
    }

    @PostMapping("/applications/{id}/stage")
    public String updateStage(@PathVariable Long id,
                              @RequestParam ApplicationStatus status,
                              @RequestParam(required = false) String notes,
                              @RequestParam(required = false) String interviewAt,
                              Authentication auth,
                              RedirectAttributes ra) {
        User actor = userService.getByEmail(auth.getName());
        Long jobId = applicationService.getById(id).getJob().getId();
        Instant interviewInstant = null;
        if (interviewAt != null && !interviewAt.isBlank()) {
            try {
                interviewInstant = LocalDateTime.parse(interviewAt.trim()).toInstant(ZoneOffset.UTC);
            } catch (Exception ex) {
                ra.addFlashAttribute("error", "Invalid interview date/time format.");
                return "redirect:/recruiter/jobs/" + jobId + "/applicants";
            }
        }
        try {
            applicationService.updateStage(id, status, notes, interviewInstant, actor);
            ra.addFlashAttribute("success", "Candidate moved to " + status.getLabel() + ".");
        } catch (ResourceException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/recruiter/jobs/" + jobId + "/applicants";
    }

    @GetMapping("/company")
    public ResponseEntity<String> companyForm(HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        User actor = userService.getByEmail(auth.getName());
        var ctx = WebSupport.ctx("Company Profile", req, auth, csrf);
        return WebSupport.html(RecruiterView.company(ctx, userService.getOrCreateCompany(actor)));
    }

    @PostMapping("/company")
    public String updateCompany(@RequestParam String name,
                                @RequestParam String industry,
                                @RequestParam(required = false) String sizeBand,
                                @RequestParam(required = false) String website,
                                @RequestParam(required = false) String location,
                                @RequestParam(required = false) String description,
                                Authentication auth,
                                RedirectAttributes ra) {
        try {
            userService.updateCompany(auth.getName(), name, industry, sizeBand, website, location, description);
            ra.addFlashAttribute("success", "Company profile updated.");
        } catch (ResourceException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/recruiter/company";
    }
}

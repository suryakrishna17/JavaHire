package com.javahire.web;

import com.javahire.domain.*;
import com.javahire.dto.PortalDtos.JobWriteRequest;
import com.javahire.service.ApplicationService;
import com.javahire.service.JobService;
import com.javahire.service.ResourceException;
import com.javahire.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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
    public String dashboard(Authentication auth, Model model) {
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

        model.addAttribute("company", company);
        model.addAttribute("jobs", jobs);
        model.addAttribute("appCounts", appCounts);
        model.addAttribute("openCount", openCount);
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("totalApplicants", totalApplicants);
        return "recruiter/dashboard";
    }

    @GetMapping("/jobs/new")
    public String newJobForm(Model model) {
        JobWriteRequest empty = new JobWriteRequest(
                "", "Backend Engineering", "Remote",
                WorkMode.REMOTE, EmploymentType.FULL_TIME, ExperienceLevel.MID,
                null, null, "USD", "", "", "", "", "", "", LocalDate.now().plusDays(45)
        );
        populateJobFormModel(model, empty, null, "Post a New Job");
        return "recruiter/job-form";
    }

    @PostMapping("/jobs")
    public String createJob(@Valid @ModelAttribute("form") JobWriteRequest form,
                            BindingResult bindingResult,
                            Authentication auth,
                            Model model,
                            RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            populateJobFormModel(model, form, null, "Post a New Job");
            return "recruiter/job-form";
        }
        try {
            User actor = userService.getByEmail(auth.getName());
            Job created = jobService.create(actor, form);
            String msg = created.getStatus() == JobStatus.OPEN
                    ? "Job published and live on JavaHire!"
                    : "Job submitted and queued for administrator review.";
            ra.addFlashAttribute("success", msg);
            return "redirect:/recruiter/dashboard";
        } catch (ResourceException ex) {
            model.addAttribute("error", ex.getMessage());
            populateJobFormModel(model, form, null, "Post a New Job");
            return "recruiter/job-form";
        }
    }

    @GetMapping("/jobs/{id}/edit")
    public String editJobForm(@PathVariable Long id, Authentication auth, Model model) {
        User actor = userService.getByEmail(auth.getName());
        Job j = jobService.getOwnedOrAdmin(id, actor);
        JobWriteRequest form = new JobWriteRequest(
                j.getTitle(), j.getCategory(), j.getLocation(), j.getWorkMode(),
                j.getEmploymentType(), j.getExperienceLevel(), j.getSalaryMin(), j.getSalaryMax(),
                j.getCurrency(), j.getSkills(), j.getSummary(), j.getDescription(),
                j.getResponsibilities(), j.getRequirements(), j.getBenefits(), j.getExpiresAt()
        );
        populateJobFormModel(model, form, id, "Edit Job Posting");
        return "recruiter/job-form";
    }

    @PostMapping("/jobs/{id}")
    public String updateJob(@PathVariable Long id,
                            @Valid @ModelAttribute("form") JobWriteRequest form,
                            BindingResult bindingResult,
                            Authentication auth,
                            Model model,
                            RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            populateJobFormModel(model, form, id, "Edit Job Posting");
            return "recruiter/job-form";
        }
        try {
            User actor = userService.getByEmail(auth.getName());
            jobService.update(id, actor, form);
            ra.addFlashAttribute("success", "Job updated successfully.");
            return "redirect:/recruiter/dashboard";
        } catch (ResourceException ex) {
            model.addAttribute("error", ex.getMessage());
            populateJobFormModel(model, form, id, "Edit Job Posting");
            return "recruiter/job-form";
        }
    }

    @PostMapping("/jobs/{id}/close")
    public String closeJob(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        User actor = userService.getByEmail(auth.getName());
        jobService.closeByRecruiter(id, actor);
        ra.addFlashAttribute("success", "Job posting closed.");
        return "redirect:/recruiter/dashboard";
    }

    @PostMapping("/jobs/{id}/delete")
    public String deleteJob(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        User actor = userService.getByEmail(auth.getName());
        jobService.delete(id, actor);
        ra.addFlashAttribute("success", "Job posting deleted.");
        return "redirect:/recruiter/dashboard";
    }

    @GetMapping("/jobs/{id}/applicants")
    public String viewApplicants(@PathVariable Long id, Authentication auth, Model model) {
        User actor = userService.getByEmail(auth.getName());
        Job job = jobService.getOwnedOrAdmin(id, actor);
        List<JobApplication> applications = applicationService.findForJob(id, actor);
        model.addAttribute("job", job);
        model.addAttribute("applications", applications);
        return "recruiter/applicants";
    }

    @PostMapping("/applications/{id}/stage")
    public String updateStage(@PathVariable Long id,
                              @RequestParam ApplicationStatus status,
                              @RequestParam(required = false) String notes,
                              @RequestParam(required = false) String interviewAt,
                              Authentication auth,
                              RedirectAttributes ra) {
        User actor = userService.getByEmail(auth.getName());
        JobApplication app = applicationService.getById(id);
        Long jobId = app.getJob().getId();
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
    public String companyForm(Authentication auth, Model model) {
        User actor = userService.getByEmail(auth.getName());
        model.addAttribute("company", userService.getOrCreateCompany(actor));
        return "recruiter/company";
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

    private void populateJobFormModel(Model model, JobWriteRequest form, Long jobId, String pageTitle) {
        model.addAttribute("form", form);
        model.addAttribute("jobId", jobId);
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("categories", JobService.CATEGORIES);
        model.addAttribute("workModes", WorkMode.values());
        model.addAttribute("employmentTypes", EmploymentType.values());
        model.addAttribute("experienceLevels", ExperienceLevel.values());
    }
}

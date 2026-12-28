package com.javahire.web;

import com.javahire.domain.*;
import com.javahire.dto.PortalDtos.JobSearchFilter;
import com.javahire.service.*;
import com.javahire.ui.JobsView;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.util.Set;

@Controller
public class JobController {

    private final JobService jobService;
    private final UserService userService;
    private final SavedJobService savedJobService;
    private final ApplicationService applicationService;
    private final ResumeStorageService resumeStorageService;

    public JobController(JobService jobService,
                         UserService userService,
                         SavedJobService savedJobService,
                         ApplicationService applicationService,
                         ResumeStorageService resumeStorageService) {
        this.jobService = jobService;
        this.userService = userService;
        this.savedJobService = savedJobService;
        this.applicationService = applicationService;
        this.resumeStorageService = resumeStorageService;
    }

    @GetMapping("/jobs")
    public ResponseEntity<String> listJobs(@RequestParam(required = false) String q,
                                           @RequestParam(required = false) String category,
                                           @RequestParam(required = false) String location,
                                           @RequestParam(required = false) WorkMode workMode,
                                           @RequestParam(required = false) EmploymentType employmentType,
                                           @RequestParam(required = false) ExperienceLevel experienceLevel,
                                           @RequestParam(required = false) Integer minSalary,
                                           @RequestParam(defaultValue = "newest") String sort,
                                           @RequestParam(defaultValue = "all") String source,
                                           @RequestParam(defaultValue = "0") int page,
                                           HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        JobSearchFilter filter = new JobSearchFilter(q, category, location, workMode, employmentType, experienceLevel, minSalary, sort, source);
        Page<Job> results = jobService.searchPublicJobs(filter, page, 12);

        Set<Long> savedIds = Set.of();
        if (auth != null) {
            User current = userService.getByEmail(auth.getName());
            if (current.getRole() == Role.SEEKER) {
                savedIds = savedJobService.savedJobIds(current.getId());
            }
        }
        var ctx = WebSupport.ctx("Browse Jobs", req, auth, csrf);
        return WebSupport.html(JobsView.list(ctx, results, filter, jobService.findCategories(), savedIds));
    }

    @GetMapping("/jobs/{id}")
    public ResponseEntity<String> jobDetail(@PathVariable Long id,
                                            HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        User current = auth != null ? userService.getByEmail(auth.getName()) : null;
        Job job = jobService.viewJob(id, current);

        boolean saved = false;
        boolean alreadyApplied = false;
        if (current != null && current.getRole() == Role.SEEKER) {
            saved = savedJobService.isSaved(current.getId(), id);
            alreadyApplied = applicationService.hasApplied(id, current.getId());
        }
        boolean canApply = current != null && current.getRole() == Role.SEEKER
                && job.getStatus() == JobStatus.OPEN && !alreadyApplied && !job.isExternal();
        var ctx = WebSupport.ctx(job.getTitle(), req, auth, csrf);
        return WebSupport.html(JobsView.detail(ctx, job, current, saved, alreadyApplied, canApply));
    }

    @PostMapping("/jobs/{id}/save")
    public String toggleSave(@PathVariable Long id,
                             @RequestHeader(value = "Referer", required = false) String referer,
                             Authentication auth,
                             RedirectAttributes ra) {
        User user = userService.getByEmail(auth.getName());
        boolean nowSaved = savedJobService.toggle(user, id);
        ra.addFlashAttribute("success", nowSaved ? "Job saved to your bookmarks." : "Job removed from saved list.");
        if (referer != null && referer.contains("/seeker/saved")) {
            return "redirect:/seeker/saved";
        }
        return "redirect:/jobs/" + id;
    }

    @PostMapping("/jobs/{id}/apply")
    public String apply(@PathVariable Long id,
                        @RequestParam(required = false) String coverLetter,
                        @RequestParam(required = false) MultipartFile resume,
                        @RequestParam(defaultValue = "false") boolean useDefaultResume,
                        Authentication auth,
                        RedirectAttributes ra) {
        User applicant = userService.getByEmail(auth.getName());
        try {
            applicationService.apply(id, applicant, coverLetter, resume, useDefaultResume);
            ra.addFlashAttribute("success", "Application submitted! Track your status from your dashboard.");
            return "redirect:/seeker/dashboard";
        } catch (ResourceException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/jobs/" + id;
        }
    }

    @GetMapping("/resumes/applications/{applicationId}")
    public ResponseEntity<Resource> downloadApplicationResume(@PathVariable Long applicationId, Authentication auth) {
        User requester = userService.getByEmail(auth.getName());
        ApplicationService.ResumeDownload dl = applicationService.downloadResume(applicationId, requester);
        return buildDownloadResponse(dl.resource(), dl.filename());
    }

    @GetMapping("/resumes/profile")
    public ResponseEntity<Resource> downloadProfileResume(Authentication auth) {
        User user = userService.getByEmail(auth.getName());
        if (user.getDefaultResumeKey() == null) {
            throw ResourceException.notFound("You haven't uploaded a default resume yet.");
        }
        Resource resource = resumeStorageService.loadAsResource(user.getDefaultResumeKey());
        return buildDownloadResponse(resource, user.getDefaultResumeName());
    }

    private ResponseEntity<Resource> buildDownloadResponse(Resource resource, String filename) {
        MediaType type = filename.toLowerCase().endsWith(".pdf")
                ? MediaType.APPLICATION_PDF
                : MediaType.APPLICATION_OCTET_STREAM;
        return ResponseEntity.ok()
                .contentType(type)
                .cacheControl(CacheControl.noStore().cachePrivate())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename, StandardCharsets.UTF_8).build().toString())
                .body(resource);
    }
}

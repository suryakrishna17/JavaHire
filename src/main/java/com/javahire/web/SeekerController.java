package com.javahire.web;

import com.javahire.domain.ApplicationStatus;
import com.javahire.domain.JobApplication;
import com.javahire.domain.User;
import com.javahire.service.ApplicationService;
import com.javahire.service.ResourceException;
import com.javahire.service.SavedJobService;
import com.javahire.service.UserService;
import com.javahire.ui.SeekerView;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/seeker")
public class SeekerController {

    private final UserService userService;
    private final ApplicationService applicationService;
    private final SavedJobService savedJobService;

    public SeekerController(UserService userService,
                            ApplicationService applicationService,
                            SavedJobService savedJobService) {
        this.userService = userService;
        this.applicationService = applicationService;
        this.savedJobService = savedJobService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<String> dashboard(HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        User user = userService.getByEmail(auth.getName());
        List<JobApplication> apps = applicationService.findForApplicant(user.getId());
        long interviews = apps.stream().filter(a -> a.getStatus() == ApplicationStatus.INTERVIEW).count();
        long shortlisted = apps.stream().filter(a -> a.getStatus() == ApplicationStatus.SHORTLISTED).count();
        long offers = apps.stream().filter(a -> a.getStatus() == ApplicationStatus.OFFERED).count();
        int savedCount = savedJobService.findForUser(user.getId()).size();
        var ctx = WebSupport.ctx("Candidate Dashboard", req, auth, csrf);
        return WebSupport.html(SeekerView.dashboard(ctx, user, apps, savedCount, shortlisted, interviews, offers));
    }

    @PostMapping("/applications/{id}/withdraw")
    public String withdraw(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        User user = userService.getByEmail(auth.getName());
        try {
            applicationService.withdraw(id, user);
            ra.addFlashAttribute("success", "Application withdrawn.");
        } catch (ResourceException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/seeker/dashboard";
    }

    @GetMapping("/saved")
    public ResponseEntity<String> savedJobs(HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        User user = userService.getByEmail(auth.getName());
        var ctx = WebSupport.ctx("Saved Jobs", req, auth, csrf);
        return WebSupport.html(SeekerView.saved(ctx, savedJobService.findForUser(user.getId())));
    }

    @GetMapping("/profile")
    public ResponseEntity<String> profileForm(HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        var ctx = WebSupport.ctx("Profile & Resume", req, auth, csrf);
        return WebSupport.html(SeekerView.profile(ctx, userService.getByEmail(auth.getName())));
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam String fullName,
                                @RequestParam(required = false) String headline,
                                @RequestParam(required = false) String location,
                                @RequestParam(required = false) String skills,
                                @RequestParam(required = false) String bio,
                                @RequestParam(required = false) String portfolioUrl,
                                @RequestParam(required = false) MultipartFile defaultResume,
                                Authentication auth,
                                RedirectAttributes ra) {
        try {
            userService.updateProfile(auth.getName(), fullName, headline, location, skills, bio, portfolioUrl, defaultResume);
            ra.addFlashAttribute("success", "Profile updated successfully.");
        } catch (ResourceException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/seeker/profile";
    }
}

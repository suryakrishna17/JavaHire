package com.javahire.web;

import com.javahire.domain.ApplicationStatus;
import com.javahire.domain.JobApplication;
import com.javahire.domain.User;
import com.javahire.service.ApplicationService;
import com.javahire.service.ResourceException;
import com.javahire.service.SavedJobService;
import com.javahire.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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
    public String dashboard(Authentication auth, Model model) {
        User user = userService.getByEmail(auth.getName());
        List<JobApplication> apps = applicationService.findForApplicant(user.getId());
        long interviews = apps.stream().filter(a -> a.getStatus() == ApplicationStatus.INTERVIEW).count();
        long shortlisted = apps.stream().filter(a -> a.getStatus() == ApplicationStatus.SHORTLISTED).count();
        long offers = apps.stream().filter(a -> a.getStatus() == ApplicationStatus.OFFERED).count();

        model.addAttribute("user", user);
        model.addAttribute("applications", apps);
        model.addAttribute("savedCount", savedJobService.findForUser(user.getId()).size());
        model.addAttribute("interviewCount", interviews);
        model.addAttribute("shortlistedCount", shortlisted);
        model.addAttribute("offerCount", offers);
        return "seeker/dashboard";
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
    public String savedJobs(Authentication auth, Model model) {
        User user = userService.getByEmail(auth.getName());
        model.addAttribute("savedJobs", savedJobService.findForUser(user.getId()));
        return "seeker/saved";
    }

    @GetMapping("/profile")
    public String profileForm(Authentication auth, Model model) {
        model.addAttribute("user", userService.getByEmail(auth.getName()));
        return "seeker/profile";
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

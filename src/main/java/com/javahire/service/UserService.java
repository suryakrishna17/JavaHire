package com.javahire.service;

import com.javahire.domain.Company;
import com.javahire.domain.DomainEvent;
import com.javahire.domain.Role;
import com.javahire.domain.User;
import com.javahire.dto.PortalDtos.RegisterRequest;
import com.javahire.repository.CompanyRepository;
import com.javahire.repository.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final ResumeStorageService resumeStorageService;
    private final ApplicationEventPublisher eventPublisher;

    public UserService(UserRepository userRepository,
                       CompanyRepository companyRepository,
                       PasswordEncoder passwordEncoder,
                       ResumeStorageService resumeStorageService,
                       ApplicationEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.passwordEncoder = passwordEncoder;
        this.resumeStorageService = resumeStorageService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public User register(RegisterRequest req) {
        if (req.role() == Role.ADMIN) {
            throw ResourceException.forbidden("Administrator accounts cannot be self-registered.");
        }
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw ResourceException.conflict("An account with this email already exists.");
        }
        if (req.role() == Role.RECRUITER && (req.companyName() == null || req.companyName().isBlank())) {
            throw ResourceException.badRequest("Company name is required for recruiter accounts.");
        }

        User user = new User(email, passwordEncoder.encode(req.password()), req.fullName().trim(), req.role());
        user = userRepository.save(user);

        if (req.role() == Role.RECRUITER) {
            String industry = (req.companyIndustry() == null || req.companyIndustry().isBlank())
                    ? "Software & Technology" : req.companyIndustry().trim();
            Company company = new Company(user, req.companyName().trim(), industry);
            companyRepository.save(company);
        }

        eventPublisher.publishEvent(new DomainEvent.UserRegistered(user.getEmail(), user.getId(), user.getRole(), Instant.now()));
        return user;
    }

    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> ResourceException.notFound("User not found."));
    }

    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> ResourceException.notFound("User not found."));
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public User updateProfile(String email, String fullName, String headline, String location,
                              String skills, String bio, String portfolioUrl, MultipartFile defaultResume) {
        User user = getByEmail(email);
        if (fullName != null && !fullName.isBlank()) {
            user.setFullName(fullName.trim());
        }
        user.setHeadline(trimToNull(headline));
        user.setLocation(trimToNull(location));
        user.setSkills(trimToNull(skills));
        user.setBio(trimToNull(bio));
        String cleanedUrl = trimToNull(portfolioUrl);
        if (cleanedUrl != null && !isHttpUrl(cleanedUrl)) {
            throw ResourceException.badRequest("Portfolio URL must start with http:// or https://");
        }
        user.setPortfolioUrl(cleanedUrl);

        if (defaultResume != null && !defaultResume.isEmpty()) {
            String previousKey = user.getDefaultResumeKey();
            ResumeStorageService.StoredResume stored = resumeStorageService.store(defaultResume);
            user.setDefaultResumeKey(stored.storageKey());
            user.setDefaultResumeName(stored.originalFilename());
            if (previousKey != null && !previousKey.equals(stored.storageKey())) {
                resumeStorageService.deleteQuietly(previousKey);
            }
        }
        return userRepository.save(user);
    }

    @Transactional
    public Company getOrCreateCompany(User recruiter) {
        return companyRepository.findByOwnerId(recruiter.getId())
                .orElseGet(() -> companyRepository.save(new Company(recruiter, recruiter.getFullName() + " Hiring", "Technology")));
    }

    @Transactional
    public Company updateCompany(String recruiterEmail, String name, String industry,
                                 String sizeBand, String website, String location, String description) {
        User recruiter = getByEmail(recruiterEmail);
        Company company = getOrCreateCompany(recruiter);
        if (name == null || name.isBlank()) {
            throw ResourceException.badRequest("Company name is required.");
        }
        company.setName(name.trim());
        company.setIndustry(industry == null || industry.isBlank() ? "Technology" : industry.trim());
        company.setSizeBand(trimToNull(sizeBand));
        String cleanedSite = trimToNull(website);
        if (cleanedSite != null && !isHttpUrl(cleanedSite)) {
            throw ResourceException.badRequest("Company website must start with http:// or https://");
        }
        company.setWebsite(cleanedSite);
        company.setLocation(trimToNull(location));
        company.setDescription(trimToNull(description));
        return companyRepository.save(company);
    }

    @Transactional
    public User setEnabled(Long targetUserId, boolean enabled, String adminEmail) {
        User target = getById(targetUserId);
        if (target.getEmail().equalsIgnoreCase(adminEmail) && !enabled) {
            throw ResourceException.badRequest("You cannot disable your own administrator account.");
        }
        target.setEnabled(enabled);
        User saved = userRepository.save(target);
        eventPublisher.publishEvent(new DomainEvent.UserStatusChanged(
                adminEmail, saved.getId(), saved.getEmail(), enabled, Instant.now()));
        return saved;
    }

    private static String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static boolean isHttpUrl(String value) {
        String lower = value.toLowerCase(java.util.Locale.ROOT);
        return lower.startsWith("https://") || lower.startsWith("http://");
    }
}

package com.javahire.service;

import com.javahire.domain.*;
import com.javahire.dto.PortalDtos.JobSearchFilter;
import com.javahire.dto.PortalDtos.JobWriteRequest;
import com.javahire.repository.JobRepository;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class JobService {

    private static final Logger log = LoggerFactory.getLogger(JobService.class);

    public static final List<String> CATEGORIES = List.of(
            "Software Engineering",
            "Data & AI",
            "Cloud & DevOps",
            "Design & Creative",
            "Product Management",
            "Marketing & Growth",
            "Sales & Business",
            "Customer Support",
            "Finance & Legal",
            "Human Resources",
            "Operations & Admin",
            "Security Engineering",
            "QA & Testing",
            "Writing & Content",
            "Backend Engineering",
            "Full-Stack Java",
            "General & Other"
    );

    private final JobRepository jobRepository;
    private final UserService userService;
    private final ApplicationEventPublisher eventPublisher;
    private final boolean autoApproveJobs;

    public JobService(JobRepository jobRepository,
                      UserService userService,
                      ApplicationEventPublisher eventPublisher,
                      @Value("${app.auto-approve-jobs:false}") boolean autoApproveJobs) {
        this.jobRepository = jobRepository;
        this.userService = userService;
        this.eventPublisher = eventPublisher;
        this.autoApproveJobs = autoApproveJobs;
    }

    @Transactional(readOnly = true)
    public Page<Job> searchPublicJobs(JobSearchFilter filter, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(size, 1), 50);
        Sort sort = switch (filter.sort() == null ? "newest" : filter.sort()) {
            case "salary_high" -> Sort.by(Sort.Order.desc("salaryMax").nullsLast(), Sort.Order.desc("createdAt"));
            case "salary_low" -> Sort.by(Sort.Order.asc("salaryMin").nullsLast(), Sort.Order.desc("createdAt"));
            case "popular" -> Sort.by(Sort.Order.desc("viewCount"), Sort.Order.desc("createdAt"));
            default -> Sort.by(Sort.Order.desc("featured"), Sort.Order.desc("createdAt"));
        };
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);
        return jobRepository.findAll(buildPublicSpec(filter), pageable);
    }

    private Specification<Job> buildPublicSpec(JobSearchFilter f) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), JobStatus.OPEN));

            if (f.q() != null && !f.q().isBlank()) {
                String pattern = "%" + f.q().trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("skills")), pattern),
                        cb.like(cb.lower(root.get("summary")), pattern),
                        cb.like(cb.lower(root.get("category")), pattern),
                        cb.like(cb.lower(root.get("externalCompany")), pattern),
                        cb.like(cb.lower(root.get("company").get("name")), pattern)
                ));
            }
            if (f.source() != null) {
                if ("direct".equalsIgnoreCase(f.source())) {
                    predicates.add(cb.isNull(root.get("externalSource")));
                } else if ("external".equalsIgnoreCase(f.source())) {
                    predicates.add(cb.isNotNull(root.get("externalSource")));
                }
            }
            if (f.category() != null && !f.category().isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("category")), f.category().trim().toLowerCase(Locale.ROOT)));
            }
            if (f.location() != null && !f.location().isBlank()) {
                String loc = "%" + f.location().trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.like(cb.lower(root.get("location")), loc));
            }
            if (f.workMode() != null) {
                predicates.add(cb.equal(root.get("workMode"), f.workMode()));
            }
            if (f.employmentType() != null) {
                predicates.add(cb.equal(root.get("employmentType"), f.employmentType()));
            }
            if (f.experienceLevel() != null) {
                predicates.add(cb.equal(root.get("experienceLevel"), f.experienceLevel()));
            }
            if (f.minSalary() != null && f.minSalary() > 0) {
                predicates.add(cb.or(
                        cb.greaterThanOrEqualTo(root.get("salaryMax"), f.minSalary()),
                        cb.greaterThanOrEqualTo(root.get("salaryMin"), f.minSalary())
                ));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    @Transactional(readOnly = true)
    public List<Job> findFeaturedJobs() {
        List<Job> featured = jobRepository.findTop6ByStatusAndFeaturedTrueOrderByCreatedAtDesc(JobStatus.OPEN);
        if (!featured.isEmpty()) {
            return featured;
        }
        return jobRepository.findByStatusOrderByFeaturedDescCreatedAtDesc(JobStatus.OPEN, PageRequest.of(0, 6)).getContent();
    }

    /**
     * Picks up to 10 diverse open roles across categories for the 3D cylindrical showcase ring.
     */
    @Transactional(readOnly = true)
    public List<Job> findShowcaseJobs() {
        List<Job> pool = jobRepository.findByStatusOrderByFeaturedDescCreatedAtDesc(
                JobStatus.OPEN, PageRequest.of(0, 50)).getContent();
        List<Job> picked = new ArrayList<>();
        java.util.Set<String> seenCats = new java.util.HashSet<>();
        // First pass: one role per distinct category for maximum variety
        for (Job j : pool) {
            if (picked.size() >= 10) break;
            if (seenCats.add(j.getCategory())) {
                picked.add(j);
            }
        }
        // Second pass: fill up to 10 if fewer than 10 categories exist
        if (picked.size() < 10) {
            for (Job j : pool) {
                if (picked.size() >= 10) break;
                if (!picked.contains(j)) {
                    picked.add(j);
                }
            }
        }
        return picked;
    }

    @Transactional
    public Job viewJob(Long id, User viewer) {
        Job job = getById(id);
        boolean canSeeUnpublished = viewer != null && (
                viewer.getRole() == Role.ADMIN || viewer.getId().equals(job.getPostedBy().getId())
        );
        if (job.getStatus() != JobStatus.OPEN && !canSeeUnpublished) {
            throw ResourceException.notFound("This job posting is not publicly available.");
        }
        job.incrementViewCount();
        return jobRepository.save(job);
    }

    @Transactional(readOnly = true)
    public Job getById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> ResourceException.notFound("Job #" + id + " not found."));
    }

    @Transactional(readOnly = true)
    public List<Job> findForRecruiter(User recruiter) {
        return recruiter.getRole() == Role.ADMIN
                ? jobRepository.findAllByOrderByCreatedAtDesc()
                : jobRepository.findByPostedByIdOrderByCreatedAtDesc(recruiter.getId());
    }

    @Transactional(readOnly = true)
    public List<Job> findAllForAdmin() {
        return jobRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<String> findCategories() {
        List<String> present = jobRepository.findDistinctCategories(JobStatus.OPEN);
        return present.isEmpty() ? CATEGORIES : present;
    }

    @Transactional
    public Job create(User poster, JobWriteRequest req) {
        validateSalaryRange(req.salaryMin(), req.salaryMax());
        Company company = userService.getOrCreateCompany(poster);
        Job job = new Job(company, poster, req.title().trim(), req.category().trim(), req.location().trim(),
                req.workMode(), req.employmentType(), req.experienceLevel(),
                req.skills().trim(), req.summary().trim(), req.description().trim());
        applyOptionalFields(job, req);
        JobStatus initialStatus = (poster.getRole() == Role.ADMIN || autoApproveJobs)
                ? JobStatus.OPEN : JobStatus.PENDING_APPROVAL;
        job.setStatus(initialStatus);
        Job saved = jobRepository.save(job);
        eventPublisher.publishEvent(new DomainEvent.JobPosted(
                poster.getEmail(), saved.getId(), saved.getTitle(), saved.getStatus(), Instant.now()));
        return saved;
    }

    @Transactional
    public Job update(Long jobId, User actor, JobWriteRequest req) {
        validateSalaryRange(req.salaryMin(), req.salaryMax());
        Job job = getOwnedOrAdmin(jobId, actor);
        job.setTitle(req.title().trim());
        job.setCategory(req.category().trim());
        job.setLocation(req.location().trim());
        job.setWorkMode(req.workMode());
        job.setEmploymentType(req.employmentType());
        job.setExperienceLevel(req.experienceLevel());
        job.setSkills(req.skills().trim());
        job.setSummary(req.summary().trim());
        job.setDescription(req.description().trim());
        applyOptionalFields(job, req);
        return jobRepository.save(job);
    }

    @Transactional
    public Job closeByRecruiter(Long jobId, User actor) {
        Job job = getOwnedOrAdmin(jobId, actor);
        job.setStatus(JobStatus.CLOSED);
        Job saved = jobRepository.save(job);
        eventPublisher.publishEvent(new DomainEvent.JobModerated(
                actor.getEmail(), saved.getId(), saved.getTitle(), JobStatus.CLOSED, "Closed by owner", Instant.now()));
        return saved;
    }

    @Transactional
    public void delete(Long jobId, User actor) {
        Job job = getOwnedOrAdmin(jobId, actor);
        jobRepository.delete(job);
    }

    @Transactional
    public Job moderate(Long jobId, JobStatus newStatus, String note, Boolean featured, User admin) {
        if (admin.getRole() != Role.ADMIN) {
            throw ResourceException.forbidden("Only administrators can moderate jobs.");
        }
        Job job = getById(jobId);
        job.setStatus(newStatus);
        job.setModerationNote(note != null && !note.isBlank() ? note.trim() : null);
        if (featured != null) {
            job.setFeatured(featured);
        }
        Job saved = jobRepository.save(job);
        eventPublisher.publishEvent(new DomainEvent.JobModerated(
                admin.getEmail(), saved.getId(), saved.getTitle(), newStatus, saved.getModerationNote(), Instant.now()));
        return saved;
    }

    @Scheduled(cron = "${app.job-expiry-cron:0 0 * * * *}")
    @Transactional
    public void expirePastDeadlineJobs() {
        List<Job> expired = jobRepository.findByStatusAndExpiresAtBefore(JobStatus.OPEN, LocalDate.now());
        if (expired.isEmpty()) return;
        for (Job job : expired) {
            job.setStatus(JobStatus.CLOSED);
            job.setModerationNote("Automatically closed after deadline (" + job.getExpiresAt() + ")");
        }
        jobRepository.saveAll(expired);
        log.info("Closed {} expired job posting(s)", expired.size());
    }

    public Job getOwnedOrAdmin(Long jobId, User actor) {
        Job job = getById(jobId);
        if (actor.getRole() != Role.ADMIN && !job.getPostedBy().getId().equals(actor.getId())) {
            throw ResourceException.forbidden("You do not have permission to manage this job.");
        }
        return job;
    }

    private static void applyOptionalFields(Job job, JobWriteRequest req) {
        job.setSalaryMin(req.salaryMin());
        job.setSalaryMax(req.salaryMax());
        job.setCurrency(req.currency().trim().toUpperCase(Locale.ROOT));
        job.setResponsibilities(trimOrNull(req.responsibilities()));
        job.setRequirements(trimOrNull(req.requirements()));
        job.setBenefits(trimOrNull(req.benefits()));
        job.setExpiresAt(req.expiresAt());
    }

    private static void validateSalaryRange(Integer min, Integer max) {
        if (min != null && max != null && min > max) {
            throw ResourceException.badRequest("Minimum salary cannot exceed maximum salary.");
        }
    }

    private static String trimOrNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

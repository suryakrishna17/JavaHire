package com.javahire.service;

import com.javahire.domain.*;
import com.javahire.repository.JobApplicationRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;

@Service
public class ApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final JobService jobService;
    private final ResumeStorageService resumeStorageService;
    private final ApplicationEventPublisher eventPublisher;

    public ApplicationService(JobApplicationRepository applicationRepository,
                              JobService jobService,
                              ResumeStorageService resumeStorageService,
                              ApplicationEventPublisher eventPublisher) {
        this.applicationRepository = applicationRepository;
        this.jobService = jobService;
        this.resumeStorageService = resumeStorageService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public JobApplication apply(Long jobId, User applicant, String coverLetter,
                                MultipartFile resumeFile, boolean useDefaultResume) {
        if (applicant.getRole() != Role.SEEKER) {
            throw ResourceException.forbidden("Only job seeker accounts can submit applications.");
        }
        Job job = jobService.getById(jobId);
        if (job.getStatus() != JobStatus.OPEN) {
            throw ResourceException.badRequest("This position is no longer accepting applications.");
        }
        if (job.isExternal()) {
            throw ResourceException.badRequest("This is an external listing — please apply directly on the company site.");
        }
        if (applicationRepository.existsByJobIdAndApplicantId(jobId, applicant.getId())) {
            throw ResourceException.conflict("You have already applied for this role.");
        }

        String storageKey;
        String originalFilename;
        if (resumeFile != null && !resumeFile.isEmpty()) {
            ResumeStorageService.StoredResume stored = resumeStorageService.store(resumeFile);
            storageKey = stored.storageKey();
            originalFilename = stored.originalFilename();
        } else if (useDefaultResume && applicant.getDefaultResumeKey() != null) {
            storageKey = applicant.getDefaultResumeKey();
            originalFilename = applicant.getDefaultResumeName();
        } else {
            throw ResourceException.badRequest("Please upload your resume (PDF, DOC, or DOCX) to apply.");
        }

        if (coverLetter != null && coverLetter.length() > 5000) {
            throw ResourceException.badRequest("Cover note must be 5,000 characters or fewer.");
        }

        JobApplication app = new JobApplication(
                job,
                applicant,
                coverLetter != null ? coverLetter.trim() : null,
                storageKey,
                originalFilename
        );
        JobApplication saved = applicationRepository.save(app);
        eventPublisher.publishEvent(new DomainEvent.ApplicationSubmitted(
                applicant.getEmail(), saved.getId(), job.getId(), job.getTitle(), Instant.now()));
        return saved;
    }

    @Transactional(readOnly = true)
    public boolean hasApplied(Long jobId, Long applicantId) {
        return applicationRepository.existsByJobIdAndApplicantId(jobId, applicantId);
    }

    @Transactional(readOnly = true)
    public List<JobApplication> findForApplicant(Long applicantId) {
        return applicationRepository.findByApplicantIdOrderByAppliedAtDesc(applicantId);
    }

    @Transactional(readOnly = true)
    public List<JobApplication> findForJob(Long jobId, User actor) {
        jobService.getOwnedOrAdmin(jobId, actor);
        return applicationRepository.findByJobIdOrderByAppliedAtDesc(jobId);
    }

    @Transactional(readOnly = true)
    public JobApplication getById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> ResourceException.notFound("Application #" + id + " not found."));
    }

    @Transactional
    public JobApplication updateStage(Long applicationId, ApplicationStatus nextStatus,
                                      String notes, Instant interviewAt, User actor) {
        JobApplication app = getById(applicationId);
        jobService.getOwnedOrAdmin(app.getJob().getId(), actor);
        ApplicationStatus current = app.getStatus();
        if (!current.canRecruiterTransitionTo(nextStatus)) {
            throw ResourceException.badRequest(
                    "Cannot move application from " + current.getLabel() + " to " + nextStatus.getLabel() + ".");
        }
        app.setStatus(nextStatus);
        if (notes != null) {
            app.setRecruiterNotes(notes.trim().isEmpty() ? null : notes.trim());
        }
        if (interviewAt != null) {
            app.setInterviewAt(interviewAt);
        }
        JobApplication saved = applicationRepository.save(app);
        if (current != nextStatus) {
            eventPublisher.publishEvent(new DomainEvent.ApplicationStageChanged(
                    actor.getEmail(), saved.getId(), saved.getJob().getId(), current, nextStatus, Instant.now()));
        }
        return saved;
    }

    @Transactional
    public JobApplication withdraw(Long applicationId, User applicant) {
        JobApplication app = getById(applicationId);
        if (!app.getApplicant().getId().equals(applicant.getId())) {
            throw ResourceException.forbidden("You can only withdraw your own applications.");
        }
        if (!app.getStatus().isWithdrawable()) {
            throw ResourceException.badRequest("This application can no longer be withdrawn.");
        }
        ApplicationStatus previous = app.getStatus();
        app.setStatus(ApplicationStatus.WITHDRAWN);
        JobApplication saved = applicationRepository.save(app);
        eventPublisher.publishEvent(new DomainEvent.ApplicationStageChanged(
                applicant.getEmail(), saved.getId(), saved.getJob().getId(), previous, ApplicationStatus.WITHDRAWN, Instant.now()));
        return saved;
    }

    public record ResumeDownload(Resource resource, String filename) {}

    @Transactional(readOnly = true)
    public ResumeDownload downloadResume(Long applicationId, User requester) {
        JobApplication app = getById(applicationId);
        boolean allowed = requester.getRole() == Role.ADMIN
                || app.getApplicant().getId().equals(requester.getId())
                || app.getJob().getPostedBy().getId().equals(requester.getId());
        if (!allowed) {
            throw ResourceException.forbidden("You are not authorized to access this resume.");
        }
        return new ResumeDownload(resumeStorageService.loadAsResource(app.getResumeStorageKey()), app.getResumeFilename());
    }
}

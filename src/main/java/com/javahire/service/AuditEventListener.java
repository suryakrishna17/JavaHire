package com.javahire.service;

import com.javahire.domain.AuditLog;
import com.javahire.domain.DomainEvent;
import com.javahire.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Processes sealed {@link DomainEvent} records asynchronously on Java Virtual Threads
 * using exhaustive switch pattern matching.
 */
@Component
public class AuditEventListener {

    private static final Logger log = LoggerFactory.getLogger(AuditEventListener.class);

    private final AuditLogRepository auditLogRepository;

    public AuditEventListener(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Async
    @EventListener
    public void onDomainEvent(DomainEvent event) {
        AuditLog entry = switch (event) {
            case DomainEvent.UserRegistered e -> new AuditLog(
                    e.actorEmail(), "USER_REGISTERED", "USER", e.userId(),
                    "New " + e.role().getLabel() + " account registered", e.occurredAt());
            case DomainEvent.UserStatusChanged e -> new AuditLog(
                    e.actorEmail(), e.enabled() ? "USER_ENABLED" : "USER_SUSPENDED", "USER", e.targetUserId(),
                    (e.enabled() ? "Re-enabled " : "Suspended ") + e.targetEmail(), e.occurredAt());
            case DomainEvent.JobPosted e -> new AuditLog(
                    e.actorEmail(), "JOB_POSTED", "JOB", e.jobId(),
                    "Posted \"" + e.title() + "\" (" + e.status().getLabel() + ")", e.occurredAt());
            case DomainEvent.JobModerated e -> new AuditLog(
                    e.actorEmail(), "JOB_MODERATED", "JOB", e.jobId(),
                    "Set \"" + e.title() + "\" to " + e.newStatus().getLabel()
                            + (e.note() != null && !e.note().isBlank() ? " — " + e.note() : ""), e.occurredAt());
            case DomainEvent.ApplicationSubmitted e -> new AuditLog(
                    e.actorEmail(), "APPLICATION_SUBMITTED", "APPLICATION", e.applicationId(),
                    "Applied to \"" + e.jobTitle() + "\" (Job #" + e.jobId() + ")", e.occurredAt());
            case DomainEvent.ApplicationStageChanged e -> new AuditLog(
                    e.actorEmail(), "STAGE_CHANGED", "APPLICATION", e.applicationId(),
                    "Job #" + e.jobId() + ": " + e.from().getLabel() + " → " + e.to().getLabel(), e.occurredAt());
        };
        auditLogRepository.save(entry);
        log.debug("Audit [{}] by {} (virtualThread={})", entry.getAction(), entry.getActorEmail(), Thread.currentThread().isVirtual());
    }
}

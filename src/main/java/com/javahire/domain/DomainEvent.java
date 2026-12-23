package com.javahire.domain;

import java.time.Instant;

/**
 * Sealed domain event hierarchy showcasing Java 21/25 algebraic data types
 * consumed via exhaustive pattern matching in {@code AuditEventListener}.
 */
public sealed interface DomainEvent permits
        DomainEvent.UserRegistered,
        DomainEvent.UserStatusChanged,
        DomainEvent.JobPosted,
        DomainEvent.JobModerated,
        DomainEvent.ApplicationSubmitted,
        DomainEvent.ApplicationStageChanged {

    String actorEmail();
    Instant occurredAt();

    record UserRegistered(String actorEmail, Long userId, Role role, Instant occurredAt) implements DomainEvent {}

    record UserStatusChanged(String actorEmail, Long targetUserId, String targetEmail, boolean enabled, Instant occurredAt) implements DomainEvent {}

    record JobPosted(String actorEmail, Long jobId, String title, JobStatus status, Instant occurredAt) implements DomainEvent {}

    record JobModerated(String actorEmail, Long jobId, String title, JobStatus newStatus, String note, Instant occurredAt) implements DomainEvent {}

    record ApplicationSubmitted(String actorEmail, Long applicationId, Long jobId, String jobTitle, Instant occurredAt) implements DomainEvent {}

    record ApplicationStageChanged(String actorEmail, Long applicationId, Long jobId, ApplicationStatus from, ApplicationStatus to, Instant occurredAt) implements DomainEvent {}
}

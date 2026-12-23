package com.javahire.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "saved_jobs", uniqueConstraints = {
        @UniqueConstraint(name = "uq_saved_user_job", columnNames = {"user_id", "job_id"})
})
public class SavedJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected SavedJob() {
    }

    public SavedJob(User user, Job job) {
        this.user = user;
        this.job = job;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Job getJob() { return job; }
    public Instant getCreatedAt() { return createdAt; }
}

package com.javahire.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 180)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 120)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(length = 180)
    private String headline;

    @Column(length = 120)
    private String location;

    @Column(length = 500)
    private String skills;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(name = "portfolio_url", length = 300)
    private String portfolioUrl;

    @Column(name = "default_resume_key", length = 255)
    private String defaultResumeKey;

    @Column(name = "default_resume_name", length = 255)
    private String defaultResumeName;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected User() {
    }

    public User(String email, String passwordHash, String fullName, Role role) {
        this.email = email.trim().toLowerCase();
        this.passwordHash = passwordHash;
        this.fullName = fullName.trim();
        this.role = role;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public Role getRole() { return role; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getPortfolioUrl() { return portfolioUrl; }
    public void setPortfolioUrl(String portfolioUrl) { this.portfolioUrl = portfolioUrl; }
    public String getDefaultResumeKey() { return defaultResumeKey; }
    public void setDefaultResumeKey(String defaultResumeKey) { this.defaultResumeKey = defaultResumeKey; }
    public String getDefaultResumeName() { return defaultResumeName; }
    public void setDefaultResumeName(String defaultResumeName) { this.defaultResumeName = defaultResumeName; }
    public Instant getCreatedAt() { return createdAt; }
}

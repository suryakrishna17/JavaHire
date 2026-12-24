package com.javahire.domain;

import jakarta.persistence.*;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "posted_by_id", nullable = false)
    private User postedBy;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(nullable = false, length = 120)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_mode", nullable = false, length = 20)
    private WorkMode workMode;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type", nullable = false, length = 20)
    private EmploymentType employmentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "experience_level", nullable = false, length = 20)
    private ExperienceLevel experienceLevel;

    @Column(name = "salary_min")
    private Integer salaryMin;

    @Column(name = "salary_max")
    private Integer salaryMax;

    @Column(nullable = false, length = 8)
    private String currency = "USD";

    @Column(nullable = false, length = 500)
    private String skills;

    @Column(nullable = false, length = 320)
    private String summary;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String responsibilities;

    @Column(columnDefinition = "TEXT")
    private String requirements;

    @Column(columnDefinition = "TEXT")
    private String benefits;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private JobStatus status = JobStatus.PENDING_APPROVAL;

    @Column(nullable = false)
    private boolean featured;

    @Column(name = "view_count", nullable = false)
    private long viewCount;

    @Column(name = "expires_at")
    private LocalDate expiresAt;

    @Column(name = "moderation_note", length = 500)
    private String moderationNote;

    @Column(name = "external_source", length = 40)
    private String externalSource;

    @Column(name = "external_id", length = 160)
    private String externalId;

    @Column(name = "external_company", length = 160)
    private String externalCompany;

    @Column(name = "apply_url", length = 500)
    private String applyUrl;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected Job() {
    }

    public Job(Company company, User postedBy, String title, String category, String location,
               WorkMode workMode, EmploymentType employmentType, ExperienceLevel experienceLevel,
               String skills, String summary, String description) {
        this.company = company;
        this.postedBy = postedBy;
        this.title = title;
        this.category = category;
        this.location = location;
        this.workMode = workMode;
        this.employmentType = employmentType;
        this.experienceLevel = experienceLevel;
        this.skills = skills;
        this.summary = summary;
        this.description = description;
    }

    @PreUpdate
    void touch() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Company getCompany() { return company; }
    public User getPostedBy() { return postedBy; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public WorkMode getWorkMode() { return workMode; }
    public void setWorkMode(WorkMode workMode) { this.workMode = workMode; }
    public EmploymentType getEmploymentType() { return employmentType; }
    public void setEmploymentType(EmploymentType employmentType) { this.employmentType = employmentType; }
    public ExperienceLevel getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(ExperienceLevel experienceLevel) { this.experienceLevel = experienceLevel; }
    public Integer getSalaryMin() { return salaryMin; }
    public void setSalaryMin(Integer salaryMin) { this.salaryMin = salaryMin; }
    public Integer getSalaryMax() { return salaryMax; }
    public void setSalaryMax(Integer salaryMax) { this.salaryMax = salaryMax; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getResponsibilities() { return responsibilities; }
    public void setResponsibilities(String responsibilities) { this.responsibilities = responsibilities; }
    public String getRequirements() { return requirements; }
    public void setRequirements(String requirements) { this.requirements = requirements; }
    public String getBenefits() { return benefits; }
    public void setBenefits(String benefits) { this.benefits = benefits; }
    public JobStatus getStatus() { return status; }
    public void setStatus(JobStatus status) { this.status = status; }
    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }
    public long getViewCount() { return viewCount; }
    public void incrementViewCount() { this.viewCount++; }
    public LocalDate getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDate expiresAt) { this.expiresAt = expiresAt; }
    public String getModerationNote() { return moderationNote; }
    public void setModerationNote(String moderationNote) { this.moderationNote = moderationNote; }
    public String getExternalSource() { return externalSource; }
    public void setExternalSource(String externalSource) { this.externalSource = externalSource; }
    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }
    public String getExternalCompany() { return externalCompany; }
    public void setExternalCompany(String externalCompany) { this.externalCompany = externalCompany; }
    public String getApplyUrl() { return applyUrl; }
    public void setApplyUrl(String applyUrl) { this.applyUrl = applyUrl; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public boolean isExternal() {
        return externalSource != null && !externalSource.isBlank() && applyUrl != null && !applyUrl.isBlank();
    }

    public String getDisplayCompanyName() {
        return (externalCompany != null && !externalCompany.isBlank()) ? externalCompany : company.getName();
    }

    public String getDisplayCompanyInitials() {
        String name = getDisplayCompanyName();
        if (name == null || name.isBlank()) return "CO";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.ROOT);
        }
        return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase(Locale.ROOT);
    }

    public String getExternalSourceLabel() {
        if (externalSource == null || externalSource.isBlank()) return "Direct";
        return switch (externalSource.toUpperCase(Locale.ROOT)) {
            case "REMOTIVE" -> "Remotive";
            case "JOBICY" -> "Jobicy";
            case "ARBEITNOW" -> "Arbeitnow";
            default -> externalSource;
        };
    }

    public List<String> getSkillList() {
        if (skills == null || skills.isBlank()) return List.of();
        return Arrays.stream(skills.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public String getSalaryDisplay() {
        if (salaryMin == null && salaryMax == null) return "Competitive";
        String symbol = switch (currency == null ? "USD" : currency.toUpperCase(Locale.ROOT)) {
            case "EUR" -> "€";
            case "GBP" -> "£";
            case "INR" -> "₹";
            default -> "$";
        };
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.US);
        if (salaryMin != null && salaryMax != null) {
            return symbol + nf.format(salaryMin) + " – " + symbol + nf.format(salaryMax);
        }
        return salaryMin != null ? "From " + symbol + nf.format(salaryMin) : "Up to " + symbol + nf.format(salaryMax);
    }
}

package com.javahire.dto;

import com.javahire.domain.*;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Immutable Java Records used across MVC forms, REST API payloads, and analytics views.
 */
public final class PortalDtos {

    private PortalDtos() {}

    public record JobSearchFilter(
            String q,
            String category,
            String location,
            WorkMode workMode,
            EmploymentType employmentType,
            ExperienceLevel experienceLevel,
            Integer minSalary,
            String sort,
            String source
    ) {
        public static JobSearchFilter empty() {
            return new JobSearchFilter(null, null, null, null, null, null, null, "newest", "all");
        }
    }

    public record JobSummaryDto(
            Long id,
            String title,
            String companyName,
            String companyInitials,
            boolean companyVerified,
            String category,
            String location,
            WorkMode workMode,
            EmploymentType employmentType,
            ExperienceLevel experienceLevel,
            String salaryDisplay,
            Integer salaryMin,
            Integer salaryMax,
            String currency,
            List<String> skills,
            String summary,
            JobStatus status,
            boolean featured,
            long viewCount,
            LocalDate expiresAt,
            Instant createdAt,
            boolean external,
            String externalSource,
            String applyUrl
    ) {
        public static JobSummaryDto from(Job j) {
            return new JobSummaryDto(
                    j.getId(), j.getTitle(), j.getDisplayCompanyName(), j.getDisplayCompanyInitials(),
                    !j.isExternal() && j.getCompany().isVerified(), j.getCategory(), j.getLocation(), j.getWorkMode(),
                    j.getEmploymentType(), j.getExperienceLevel(), j.getSalaryDisplay(),
                    j.getSalaryMin(), j.getSalaryMax(), j.getCurrency(), j.getSkillList(),
                    j.getSummary(), j.getStatus(), j.isFeatured(), j.getViewCount(),
                    j.getExpiresAt(), j.getCreatedAt(),
                    j.isExternal(), j.getExternalSource(), j.getApplyUrl()
            );
        }
    }

    public record SyncResult(
            int added,
            int skippedDuplicates,
            int failedSources,
            String summary
    ) {}

    public record JobDetailDto(
            JobSummaryDto summary,
            String description,
            String responsibilities,
            String requirements,
            String benefits,
            String companyIndustry,
            String companySizeBand,
            String companyWebsite,
            String companyLocation,
            String companyDescription
    ) {
        public static JobDetailDto from(Job j) {
            Company c = j.getCompany();
            return new JobDetailDto(
                    JobSummaryDto.from(j),
                    j.getDescription(), j.getResponsibilities(), j.getRequirements(), j.getBenefits(),
                    c.getIndustry(), c.getSizeBand(), c.getWebsite(), c.getLocation(), c.getDescription()
            );
        }
    }

    public record JobWriteRequest(
            @NotBlank @Size(max = 160) String title,
            @NotBlank @Size(max = 80) String category,
            @NotBlank @Size(max = 120) String location,
            @NotNull WorkMode workMode,
            @NotNull EmploymentType employmentType,
            @NotNull ExperienceLevel experienceLevel,
            @Min(0) @Max(50000000) Integer salaryMin,
            @Min(0) @Max(50000000) Integer salaryMax,
            @NotBlank @Size(max = 8) String currency,
            @NotBlank @Size(max = 500) String skills,
            @NotBlank @Size(max = 320) String summary,
            @NotBlank @Size(max = 10000) String description,
            @Size(max = 5000) String responsibilities,
            @Size(max = 5000) String requirements,
            @Size(max = 3000) String benefits,
            LocalDate expiresAt
    ) {}

    public record RegisterRequest(
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Email @Size(max = 180) String email,
            @NotBlank @Size(min = 8, max = 100) String password,
            @NotNull Role role,
            @Size(max = 160) String companyName,
            @Size(max = 100) String companyIndustry
    ) {}

    public record UserProfileDto(
            Long id,
            String email,
            String fullName,
            Role role,
            boolean enabled,
            String headline,
            String location,
            String skills,
            String bio,
            String portfolioUrl,
            String defaultResumeName,
            Instant createdAt
    ) {
        public static UserProfileDto from(User u) {
            return new UserProfileDto(
                    u.getId(), u.getEmail(), u.getFullName(), u.getRole(), u.isEnabled(),
                    u.getHeadline(), u.getLocation(), u.getSkills(), u.getBio(),
                    u.getPortfolioUrl(), u.getDefaultResumeName(), u.getCreatedAt()
            );
        }
    }

    public record ApplicationDto(
            Long id,
            Long jobId,
            String jobTitle,
            String companyName,
            Long applicantId,
            String applicantName,
            String applicantEmail,
            ApplicationStatus status,
            String coverLetter,
            String resumeFilename,
            String recruiterNotes,
            Instant interviewAt,
            Instant appliedAt,
            Instant updatedAt
    ) {
        public static ApplicationDto from(JobApplication a) {
            return new ApplicationDto(
                    a.getId(), a.getJob().getId(), a.getJob().getTitle(), a.getJob().getCompany().getName(),
                    a.getApplicant().getId(), a.getApplicant().getFullName(), a.getApplicant().getEmail(),
                    a.getStatus(), a.getCoverLetter(), a.getResumeFilename(), a.getRecruiterNotes(),
                    a.getInterviewAt(), a.getAppliedAt(), a.getUpdatedAt()
            );
        }
    }

    public record ApplicationStageRequest(
            @NotNull ApplicationStatus status,
            @Size(max = 2000) String notes,
            Instant interviewAt
    ) {}

    public record ModerationRequest(
            @NotNull JobStatus status,
            @Size(max = 500) String note,
            Boolean featured
    ) {}

    public record NamedCount(String label, long count, int percent) {}

    public record PortalStats(
            long totalUsers,
            long seekers,
            long recruiters,
            long totalJobs,
            long openJobs,
            long pendingJobs,
            long closedJobs,
            long totalApplications,
            long offeredApplications,
            long totalCompanies,
            List<NamedCount> jobsByCategory,
            List<NamedCount> applicationsByStatus,
            List<NamedCount> jobsByType
    ) {}

    public record JavaRuntimeSnapshot(
            String javaVersion,
            String javaVendor,
            String vmName,
            String springBootVersion,
            boolean virtualThreadsEnabled,
            int availableProcessors,
            int liveThreadCount,
            long heapUsedMb,
            long heapMaxMb,
            int heapUsagePercent,
            long uptimeSeconds,
            String databaseProduct,
            String activeProfile
    ) {}

    public record PageResponse<T>(
            List<T> content,
            int page,
            int size,
            long totalElements,
            int totalPages
    ) {}
}

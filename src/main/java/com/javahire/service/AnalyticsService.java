package com.javahire.service;

import com.javahire.domain.ApplicationStatus;
import com.javahire.domain.EmploymentType;
import com.javahire.domain.JobStatus;
import com.javahire.domain.Role;
import com.javahire.dto.PortalDtos.JavaRuntimeSnapshot;
import com.javahire.dto.PortalDtos.NamedCount;
import com.javahire.dto.PortalDtos.PortalStats;
import com.javahire.repository.CompanyRepository;
import com.javahire.repository.JobApplicationRepository;
import com.javahire.repository.JobRepository;
import com.javahire.repository.UserRepository;
import org.springframework.boot.SpringBootVersion;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.sql.Connection;
import java.util.List;

@Service
public class AnalyticsService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final DataSource dataSource;
    private final Environment environment;

    public AnalyticsService(UserRepository userRepository,
                            CompanyRepository companyRepository,
                            JobRepository jobRepository,
                            JobApplicationRepository applicationRepository,
                            DataSource dataSource,
                            Environment environment) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.dataSource = dataSource;
        this.environment = environment;
    }

    @Transactional(readOnly = true)
    public PortalStats getPortalStats() {
        long openJobs = jobRepository.countByStatus(JobStatus.OPEN);
        long totalApps = applicationRepository.count();

        List<NamedCount> byCategory = toNamedCounts(jobRepository.countByCategoryForStatus(JobStatus.OPEN), openJobs, k -> k.toString());
        List<NamedCount> byStatus = toNamedCounts(applicationRepository.countGroupedByStatus(), totalApps,
                k -> ((ApplicationStatus) k).getLabel());
        List<NamedCount> byType = toNamedCounts(jobRepository.countByEmploymentType(JobStatus.OPEN), openJobs,
                k -> ((EmploymentType) k).getLabel());

        return new PortalStats(
                userRepository.count(),
                userRepository.countByRole(Role.SEEKER),
                userRepository.countByRole(Role.RECRUITER),
                jobRepository.count(),
                openJobs,
                jobRepository.countByStatus(JobStatus.PENDING_APPROVAL),
                jobRepository.countByStatus(JobStatus.CLOSED),
                totalApps,
                applicationRepository.countByStatus(ApplicationStatus.OFFERED),
                companyRepository.count(),
                byCategory,
                byStatus,
                byType
        );
    }

    public JavaRuntimeSnapshot getRuntimeSnapshot() {
        MemoryMXBean memory = ManagementFactory.getMemoryMXBean();
        long usedMb = memory.getHeapMemoryUsage().getUsed() / (1024 * 1024);
        long maxMb = Math.max(1, memory.getHeapMemoryUsage().getMax() / (1024 * 1024));
        int pct = (int) Math.min(100, Math.round((usedMb * 100.0) / maxMb));
        long uptimeSec = ManagementFactory.getRuntimeMXBean().getUptime() / 1000;
        int liveThreads = ManagementFactory.getThreadMXBean().getThreadCount();
        boolean virtualEnabled = Boolean.parseBoolean(environment.getProperty("spring.threads.virtual.enabled", "false"));
        String[] profiles = environment.getActiveProfiles();
        String profile = profiles.length > 0 ? String.join(", ", profiles) : "default (H2)";

        String dbProduct = "Unknown";
        try (Connection conn = dataSource.getConnection()) {
            dbProduct = conn.getMetaData().getDatabaseProductName() + " " + conn.getMetaData().getDatabaseProductVersion();
        } catch (Exception ignored) {
            // Keep safe fallback label
        }

        return new JavaRuntimeSnapshot(
                System.getProperty("java.version"),
                System.getProperty("java.vendor"),
                System.getProperty("java.vm.name"),
                SpringBootVersion.getVersion(),
                virtualEnabled,
                Runtime.getRuntime().availableProcessors(),
                liveThreads,
                usedMb,
                maxMb,
                pct,
                uptimeSec,
                dbProduct,
                profile
        );
    }

    private static List<NamedCount> toNamedCounts(List<Object[]> rows, long total,
                                                  java.util.function.Function<Object, String> labelFn) {
        long max = Math.max(1, total);
        return rows.stream()
                .map(r -> {
                    long count = ((Number) r[1]).longValue();
                    int pct = (int) Math.min(100, Math.round((count * 100.0) / max));
                    return new NamedCount(labelFn.apply(r[0]), count, pct);
                })
                .toList();
    }
}

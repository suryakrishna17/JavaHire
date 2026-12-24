package com.javahire;

import com.javahire.domain.JobStatus;
import com.javahire.domain.Role;
import com.javahire.dto.PortalDtos.JobSearchFilter;
import com.javahire.dto.PortalDtos.RegisterRequest;
import com.javahire.service.AnalyticsService;
import com.javahire.service.JobService;
import com.javahire.service.ResourceException;
import com.javahire.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class JavaHireApplicationTests {

    @Autowired
    private JobService jobService;

    @Autowired
    private UserService userService;

    @Autowired
    private AnalyticsService analyticsService;

    @Test
    void contextLoadsWithSeededPortalData() {
        var stats = analyticsService.getPortalStats();
        assertTrue(stats.openJobs() >= 10);
        assertEquals(1, stats.pendingJobs());
        assertTrue(stats.totalUsers() >= 6);
    }

    @Test
    void dynamicSearchFiltersOpenJobsOnly() {
        var page = jobService.searchPublicJobs(
                new JobSearchFilter("Virtual Threads", null, null, null, null, null, null, "newest", "all"), 0, 10);
        assertEquals(1, page.getTotalElements());
        assertEquals(JobStatus.OPEN, page.getContent().getFirst().getStatus());

        var pendingSearch = jobService.searchPublicJobs(
                new JobSearchFilter("Distributed Ledger Core", null, null, null, null, null, null, "newest", "all"), 0, 10);
        assertEquals(0, pendingSearch.getTotalElements());

        var externalOnly = jobService.searchPublicJobs(
                new JobSearchFilter(null, null, null, null, null, null, null, "newest", "external"), 0, 10);
        assertEquals(0, externalOnly.getTotalElements());
    }

    @Test
    void blocksSelfRegistrationAsAdmin() {
        var bad = new RegisterRequest("Bad Actor", "hacker@example.com", "Password@123", Role.ADMIN, null, null);
        assertThrows(ResourceException.class, () -> userService.register(bad));
    }

    @Test
    void runtimeSnapshotReportsJavaVersionAndVirtualThreads() {
        var rt = analyticsService.getRuntimeSnapshot();
        assertNotNull(rt.javaVersion());
        assertTrue(rt.virtualThreadsEnabled());
        assertTrue(rt.availableProcessors() >= 1);
    }
}

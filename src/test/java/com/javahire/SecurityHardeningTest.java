package com.javahire;

import com.javahire.config.RateLimitFilter;
import com.javahire.config.ResumeStorageProperties;
import com.javahire.service.ResumeStorageService;
import com.javahire.ui.AuthView;
import com.javahire.ui.LayoutView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.web.csrf.DefaultCsrfToken;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SecurityHardeningTest {

    private static final byte[] VALID_PDF = "%PDF-1.4\n%%EOF\n".getBytes(StandardCharsets.US_ASCII);

    @TempDir
    Path tempDir;

    @Test
    void rateLimitFilterBlocksExcessAuthRequests() throws Exception {
        RateLimitFilter filter = new RateLimitFilter();
        for (int i = 0; i < 20; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("POST", "/login");
            req.setRemoteAddr("198.51.100.10");
            MockHttpServletResponse res = new MockHttpServletResponse();
            filter.doFilter(req, res, new MockFilterChain());
            assertEquals(200, res.getStatus());
        }
        MockHttpServletRequest blocked = new MockHttpServletRequest("POST", "/login");
        blocked.setRemoteAddr("198.51.100.10");
        MockHttpServletResponse blockedRes = new MockHttpServletResponse();
        filter.doFilter(blocked, blockedRes, new MockFilterChain());
        assertEquals(429, blockedRes.getStatus());
        assertEquals("60", blockedRes.getHeader("Retry-After"));
    }

    @Test
    void loginViewNeverExposesAdminPassword() {
        var csrf = new DefaultCsrfToken("X-CSRF-TOKEN", "_csrf", "tok-abc");
        var ctx = new LayoutView.PageContext("Sign In", null, csrf, null, null);

        String withDemo = AuthView.login(ctx, false, false, true);
        assertFalse(withDemo.contains("Admin@123"));
        assertFalse(withDemo.contains("admin@javahire.dev"));
        assertTrue(withDemo.contains("alex.dev@javahire.dev"));

        String prod = AuthView.login(ctx, false, false, false);
        assertFalse(prod.contains("Seeker@123"));
        assertFalse(prod.contains("Recruiter@123"));
        assertFalse(prod.contains("Admin@123"));
    }

    @Test
    void deleteQuietlyRemovesValidFileAndIgnoresTraversal() {
        ResumeStorageService storage = new ResumeStorageService(new ResumeStorageProperties(tempDir.toString(), 1024 * 1024));
        var stored = storage.storeBytes("cv.pdf", VALID_PDF);
        assertTrue(Files.exists(tempDir.resolve(stored.storageKey())));

        storage.deleteQuietly("../../etc/passwd");
        storage.deleteQuietly(stored.storageKey());
        assertFalse(Files.exists(tempDir.resolve(stored.storageKey())));
    }
}

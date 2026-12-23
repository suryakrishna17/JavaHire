package com.javahire;

import com.javahire.domain.ApplicationStatus;
import com.javahire.config.ResumeStorageProperties;
import com.javahire.service.ResourceException;
import com.javahire.service.ResumeStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ResumeStorageServiceTest {

    private static final byte[] VALID_PDF = "%PDF-1.4\n%%EOF\n".getBytes(StandardCharsets.US_ASCII);

    @TempDir
    Path tempDir;

    @Test
    void storesValidPdfWithUuidKey() {
        ResumeStorageService service = new ResumeStorageService(new ResumeStorageProperties(tempDir.toString(), 1024 * 1024));
        MockMultipartFile file = new MockMultipartFile("resume", "my resume.pdf", "application/pdf", VALID_PDF);

        var stored = service.store(file);

        assertTrue(stored.storageKey().endsWith(".pdf"));
        assertNotEquals("my resume.pdf", stored.storageKey());
        assertTrue(service.loadAsResource(stored.storageKey()).exists());
    }

    @Test
    void rejectsFakePdfMagicBytes() {
        ResumeStorageService service = new ResumeStorageService(new ResumeStorageProperties(tempDir.toString(), 1024 * 1024));
        MockMultipartFile spoofed = new MockMultipartFile("resume", "evil.pdf", "application/pdf", "not a pdf file".getBytes(StandardCharsets.UTF_8));

        assertThrows(ResourceException.class, () -> service.store(spoofed));
    }

    @Test
    void rejectsUnsupportedExtension() {
        ResumeStorageService service = new ResumeStorageService(new ResumeStorageProperties(tempDir.toString(), 1024 * 1024));
        MockMultipartFile exe = new MockMultipartFile("resume", "script.sh", "text/plain", "#!/bin/sh".getBytes(StandardCharsets.UTF_8));

        assertThrows(ResourceException.class, () -> service.store(exe));
    }

    @Test
    void rejectsPathTraversalOnLoad() {
        ResumeStorageService service = new ResumeStorageService(new ResumeStorageProperties(tempDir.toString(), 1024 * 1024));

        assertThrows(ResourceException.class, () -> service.loadAsResource("../../etc/passwd"));
    }

    @Test
    void enforcesApplicationPipelineStateMachine() {
        assertTrue(ApplicationStatus.SUBMITTED.canRecruiterTransitionTo(ApplicationStatus.SHORTLISTED));
        assertTrue(ApplicationStatus.INTERVIEW.canRecruiterTransitionTo(ApplicationStatus.OFFERED));
        assertFalse(ApplicationStatus.REJECTED.canRecruiterTransitionTo(ApplicationStatus.INTERVIEW));
        assertFalse(ApplicationStatus.WITHDRAWN.canRecruiterTransitionTo(ApplicationStatus.OFFERED));
        assertFalse(ApplicationStatus.OFFERED.isWithdrawable());
        assertTrue(ApplicationStatus.SUBMITTED.isWithdrawable());
    }
}

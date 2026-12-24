package com.javahire.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExternalJobSyncServiceTest {

    @Test
    void normalizesAllJobTypesAcrossCategories() {
        assertEquals("Design & Creative", ExternalJobSyncService.normalizeCategory("Design", "Senior Product Designer"));
        assertEquals("Marketing & Growth", ExternalJobSyncService.normalizeCategory("Marketing", "Growth SEO Lead"));
        assertEquals("Sales & Business", ExternalJobSyncService.normalizeCategory("Sales", "Account Executive"));
        assertEquals("Customer Support", ExternalJobSyncService.normalizeCategory("", "Customer Success Specialist"));
        assertEquals("Finance & Legal", ExternalJobSyncService.normalizeCategory("Finance", "Senior Accountant"));
        assertEquals("Human Resources", ExternalJobSyncService.normalizeCategory("", "Technical Recruiter"));
        assertEquals("Data & AI", ExternalJobSyncService.normalizeCategory("Data", "Machine Learning Analyst"));
        assertEquals("Software Engineering", ExternalJobSyncService.normalizeCategory("Software Development", "React Developer"));
    }

    @Test
    void stripsHtmlTagsAndDecodesEntities() {
        String raw = "<p>Hello &amp; welcome!</p><ul><li>Build <b>great</b> things&nbsp;&#39;now&#39;</li></ul>";
        String cleaned = ExternalJobSyncService.cleanHtml(raw);
        assertFalse(cleaned.contains("<"));
        assertFalse(cleaned.contains(">"));
        assertTrue(cleaned.contains("Hello & welcome!"));
        assertTrue(cleaned.contains("'now'"));
    }
}

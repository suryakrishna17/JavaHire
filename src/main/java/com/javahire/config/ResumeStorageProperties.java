package com.javahire.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.upload")
public record ResumeStorageProperties(
        String dir,
        long maxBytes
) {
    public ResumeStorageProperties {
        if (dir == null || dir.isBlank()) {
            dir = "./data/resumes";
        }
        if (maxBytes <= 0) {
            maxBytes = 5_242_880L;
        }
    }
}

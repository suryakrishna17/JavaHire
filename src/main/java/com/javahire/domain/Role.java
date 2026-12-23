package com.javahire.domain;

public enum Role {
    SEEKER("Job Seeker"),
    RECRUITER("Recruiter"),
    ADMIN("Administrator");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

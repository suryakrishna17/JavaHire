package com.javahire.domain;

public enum JobStatus {
    PENDING_APPROVAL("Pending Review"),
    OPEN("Open"),
    CLOSED("Closed"),
    REJECTED("Rejected");

    private final String label;

    JobStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

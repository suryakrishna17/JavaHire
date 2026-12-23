package com.javahire.domain;

public enum ExperienceLevel {
    ENTRY("Entry Level"),
    MID("Mid Level"),
    SENIOR("Senior"),
    LEAD("Lead / Staff");

    private final String label;

    ExperienceLevel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

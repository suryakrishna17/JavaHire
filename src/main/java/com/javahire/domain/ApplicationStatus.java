package com.javahire.domain;

import java.util.EnumSet;
import java.util.Set;

/**
 * Hiring pipeline state machine encoded directly on the enum using Java switch expressions.
 */
public enum ApplicationStatus {
    SUBMITTED("Submitted"),
    REVIEWING("In Review"),
    SHORTLISTED("Shortlisted"),
    INTERVIEW("Interview"),
    OFFERED("Offered"),
    REJECTED("Rejected"),
    WITHDRAWN("Withdrawn");

    private final String label;

    ApplicationStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public Set<ApplicationStatus> allowedRecruiterTransitions() {
        return switch (this) {
            case SUBMITTED -> EnumSet.of(REVIEWING, SHORTLISTED, INTERVIEW, REJECTED);
            case REVIEWING -> EnumSet.of(SHORTLISTED, INTERVIEW, OFFERED, REJECTED);
            case SHORTLISTED -> EnumSet.of(INTERVIEW, OFFERED, REJECTED);
            case INTERVIEW -> EnumSet.of(OFFERED, REJECTED);
            case OFFERED, REJECTED, WITHDRAWN -> EnumSet.noneOf(ApplicationStatus.class);
        };
    }

    public boolean canRecruiterTransitionTo(ApplicationStatus next) {
        return this == next || allowedRecruiterTransitions().contains(next);
    }

    public boolean isWithdrawable() {
        return this == SUBMITTED || this == REVIEWING || this == SHORTLISTED || this == INTERVIEW;
    }
}

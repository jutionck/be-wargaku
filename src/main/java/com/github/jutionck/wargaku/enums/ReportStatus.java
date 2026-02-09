package com.github.jutionck.wargaku.enums;

import lombok.Getter;

public enum ReportStatus {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved"),
    REJECTED("Rejected");

    @Getter
    private final String displayName;

    ReportStatus(String displayName) {
        this.displayName = displayName;
    }
}

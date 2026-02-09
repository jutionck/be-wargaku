package com.github.jutionck.wargaku.enums;

import lombok.Getter;

public enum ReportCategory {
    SECURITY("Security"),
    INFRASTRUCTURE("Infrastructure"),
    CLEANLINESS("Cleanliness"),
    NOISE("Noise Complaint"),
    OTHER("Other");

    @Getter
    private final String displayName;

    ReportCategory(String displayName) {
        this.displayName = displayName;
    }
}

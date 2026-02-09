package com.github.jutionck.wargaku.enums;

import lombok.Getter;

public enum AnnouncementPriority {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    URGENT("Urgent");

    @Getter
    private final String displayName;

    AnnouncementPriority(String displayName) {
        this.displayName = displayName;
    }
}

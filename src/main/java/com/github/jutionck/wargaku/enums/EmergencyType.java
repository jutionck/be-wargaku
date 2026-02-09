package com.github.jutionck.wargaku.enums;

import lombok.Getter;

public enum EmergencyType {
    FIRE("Fire"),
    MEDICAL("Medical Emergency"),
    SECURITY("Security Threat"),
    NATURAL_DISASTER("Natural Disaster"),
    OTHER("Other Emergency");

    @Getter
    private final String displayName;

    EmergencyType(String displayName) {
        this.displayName = displayName;
    }
}

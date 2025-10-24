package com.github.jutionck.wargaku.enums;

import lombok.Getter;

public enum UserRole {
    RESIDENCE("RESIDENCE"),
    ADMIN("ADMIN");

    @Getter
    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getRoleName() {
        return "ROLE_" + this.name();
    }
}

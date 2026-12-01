package com.aispringmanager.role;

public record RoleSummary(long id, String name, String code, String description,
        int members, int permissions, boolean enabled, boolean builtIn) {
}

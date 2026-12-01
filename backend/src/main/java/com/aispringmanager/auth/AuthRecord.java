package com.aispringmanager.auth;

public record AuthRecord(
        long id,
        String account,
        String name,
        boolean enabled,
        String passwordHash) {
}

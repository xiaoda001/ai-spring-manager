package com.aispringmanager.permission;

public record PermissionResponse(long id, String name, String type, String code,
        String route, String roles, boolean enabled, boolean builtIn) {
}

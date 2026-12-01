package com.aispringmanager.role;

import java.util.List;

public record RoleResponse(long id, String name, String code, String description,
        int members, int permissions, boolean enabled, boolean builtIn, List<Long> permissionIds) {
}

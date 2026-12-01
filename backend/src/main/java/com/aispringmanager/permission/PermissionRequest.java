package com.aispringmanager.permission;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PermissionRequest(
        @NotBlank @Size(max = 80) String name,
        @NotBlank @Pattern(regexp = "菜单|操作") String type,
        @NotBlank @Size(max = 100) @Pattern(regexp = "[a-z][a-z0-9_-]*:[a-z][a-z0-9_-]*") String code,
        @Size(max = 190) String route
) {
}

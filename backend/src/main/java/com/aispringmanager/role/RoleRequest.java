package com.aispringmanager.role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record RoleRequest(
        @NotBlank @Size(max = 80) String name,
        @NotBlank @Size(max = 80) @Pattern(regexp = "[A-Za-z][A-Za-z0-9_]*") String code,
        @Size(max = 255) String description,
        List<@NotNull @Positive Long> permissionIds
) {
}

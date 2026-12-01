package com.aispringmanager.auth;

import java.time.Instant;
import java.util.List;
import com.aispringmanager.security.AuthorizationMapper.UserRoleOption;

public record LoginResponse(
        String accessToken,
        String tokenType,
        Instant expiresAt,
        AuthenticatedUser user) {

    public record AuthenticatedUser(long id, String account, String name,
            List<UserRoleOption> roles, List<String> permissions) {
    }
}

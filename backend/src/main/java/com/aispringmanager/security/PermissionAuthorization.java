package com.aispringmanager.security;

import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component("permissionAuthorization")
public class PermissionAuthorization {

    private final AuthorizationMapper authorizationMapper;

    public PermissionAuthorization(AuthorizationMapper authorizationMapper) {
        this.authorizationMapper = authorizationMapper;
    }

    // 每次调用都查当前数据库授权，避免角色或权限调整后旧 JWT 继续保留已撤销的权限。
    public boolean has(Authentication authentication, String permissionCode) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        try {
            long userId = Long.parseLong(authentication.getName());
            if (authorizationMapper.countEnabledUser(userId) == 0) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "账号已停用，请重新登录");
            }
            return authorizationMapper.countUserPermission(userId, permissionCode) > 0;
        } catch (NumberFormatException exception) {
            return false;
        }
    }
}

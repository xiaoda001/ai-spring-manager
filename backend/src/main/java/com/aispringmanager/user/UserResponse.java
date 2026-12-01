package com.aispringmanager.user;

import java.time.LocalDateTime;
import java.util.List;

public record UserResponse(
        Long id,
        String name,
        String account,
        String email,
        List<Long> roleIds,
        List<String> roles,
        boolean enabled,
        LocalDateTime createdAt
) {
    // 只把 API 需要的字段发给前端，避免直接暴露数据库对象。
    static UserResponse from(UserRecord user, List<UserRoleMapper.AssignedRole> assignedRoles) {
        return new UserResponse(
                user.getId(),
                user.getDisplayName(),
                user.getUsername(),
                user.getEmail(),
                assignedRoles.stream().map(UserRoleMapper.AssignedRole::id).toList(),
                assignedRoles.stream().map(UserRoleMapper.AssignedRole::name).toList(),
                user.isEnabled(),
                user.getCreatedAt()
        );
    }
}

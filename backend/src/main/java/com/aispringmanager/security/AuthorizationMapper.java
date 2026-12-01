package com.aispringmanager.security;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AuthorizationMapper {

    @Select("SELECT COUNT(*) FROM sys_user WHERE id = #{userId} AND enabled = TRUE")
    int countEnabledUser(long userId);

    @Select("""
            SELECT COUNT(*)
            FROM sys_user u
            JOIN sys_user_role ur ON ur.user_id = u.id
            JOIN sys_role r ON r.id = ur.role_id
            JOIN sys_role_permission rp ON rp.role_id = r.id
            JOIN sys_permission p ON p.id = rp.permission_id
            WHERE u.id = #{userId}
              AND u.enabled = TRUE
              AND r.enabled = TRUE
              AND p.enabled = TRUE
              AND p.permission_code = #{permissionCode}
            """)
    int countUserPermission(@Param("userId") long userId, @Param("permissionCode") String permissionCode);

    @Select("""
            SELECT DISTINCT p.permission_code
            FROM sys_user u
            JOIN sys_user_role ur ON ur.user_id = u.id
            JOIN sys_role r ON r.id = ur.role_id
            JOIN sys_role_permission rp ON rp.role_id = r.id
            JOIN sys_permission p ON p.id = rp.permission_id
            WHERE u.id = #{userId}
              AND u.enabled = TRUE
              AND r.enabled = TRUE
              AND p.enabled = TRUE
            ORDER BY p.permission_code
            """)
    List<String> findPermissionCodes(long userId);

    @Select("""
            SELECT r.id, r.role_name AS name, r.role_code AS code, r.enabled
            FROM sys_user_role ur
            JOIN sys_role r ON r.id = ur.role_id
            WHERE ur.user_id = #{userId}
            ORDER BY r.id
            """)
    List<UserRoleOption> findRoles(long userId);

    record UserRoleOption(long id, String name, String code, boolean enabled) {
    }
}

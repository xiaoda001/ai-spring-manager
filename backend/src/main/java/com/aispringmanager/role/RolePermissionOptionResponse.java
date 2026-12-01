package com.aispringmanager.role;

/** 角色权限分配表单使用的最小权限选项。 */
public record RolePermissionOptionResponse(long id, String name, String code, boolean enabled) {
}

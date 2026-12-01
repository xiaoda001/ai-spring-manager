package com.aispringmanager.user;

/** 用户管理表单可分配的角色选项，不暴露角色权限等管理信息。 */
public record UserRoleOptionResponse(long id, String name) {
}

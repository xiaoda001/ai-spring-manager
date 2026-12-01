-- 角色分配与用户资料编辑分开授权，避免用户管理权限被用于提升账号权限。
INSERT IGNORE INTO sys_permission (permission_name, permission_type, permission_code, route_path, is_builtin)
VALUES ('用户角色分配', '操作', 'users:roles:assign', '', TRUE);

-- 只有系统管理员默认获得角色分配权限；其他角色由管理员按需授权。
INSERT IGNORE INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r
JOIN sys_permission p ON p.permission_code = 'users:roles:assign'
WHERE r.role_code = 'ADMIN';

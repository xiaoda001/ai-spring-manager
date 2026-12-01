-- 权限码统一为 resource:action 两段格式，保留已有用户-角色关联。
UPDATE sys_permission
SET permission_code = 'users:assign-roles', permission_name = '用户角色分配'
WHERE permission_code = 'users:roles:assign';

-- 角色权限分配是独立的高风险操作，默认只交给系统管理员。
INSERT IGNORE INTO sys_permission (permission_name, permission_type, permission_code, route_path, is_builtin)
VALUES ('角色权限分配', '操作', 'roles:assign-permissions', '', TRUE);

INSERT IGNORE INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r
JOIN sys_permission p ON p.permission_code = 'roles:assign-permissions'
WHERE r.role_code = 'ADMIN';

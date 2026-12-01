-- 给现有角色加上内置标记。首个数据库版本中创建的四个模板角色不能被停用或删除。
ALTER TABLE sys_role
    ADD COLUMN is_builtin BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE sys_permission
    ADD COLUMN is_builtin BOOLEAN NOT NULL DEFAULT FALSE;

UPDATE sys_role
SET is_builtin = TRUE
WHERE role_code IN ('ADMIN', 'OPERATIONS', 'EDITOR', 'VIEWER');

UPDATE sys_permission
SET is_builtin = TRUE
WHERE permission_code IN (
    'dashboard:view', 'users:view', 'users:create', 'users:update', 'users:status', 'users:delete',
    'roles:view', 'roles:create', 'roles:update', 'roles:status', 'roles:delete',
    'permissions:view', 'permissions:create', 'permissions:update', 'permissions:status', 'permissions:delete',
    'logs:view'
);

-- 用户和角色改为多对多；保留 sys_user.role_name 供旧数据和页面迁移期间兼容。
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE
);

-- 若旧用户引用了角色表中不存在的名称，先建立无权限的迁移角色，避免升级后丢失归属信息。
INSERT IGNORE INTO sys_role (role_name, role_code, description)
SELECT DISTINCT u.role_name,
       CONCAT('LEGACY_', LEFT(SHA2(u.role_name, 256), 16)),
       '从旧用户角色字段迁移；请管理员检查并分配权限'
FROM sys_user u
LEFT JOIN sys_role r ON r.role_name = u.role_name
WHERE r.id IS NULL AND u.role_name <> '';

-- 将旧的单角色字段回填到关联表，保证升级后既有用户仍保留原角色。
INSERT IGNORE INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id
FROM sys_user u
JOIN sys_role r ON r.role_name = u.role_name;

-- 为每种受保护的写操作建立独立权限码，便于按最小权限授权。
INSERT IGNORE INTO sys_permission (permission_name, permission_type, permission_code, route_path) VALUES
    ('用户停用/启用', '操作', 'users:status', ''),
    ('用户删除', '操作', 'users:delete', ''),
    ('角色新增', '操作', 'roles:create', ''),
    ('角色编辑', '操作', 'roles:update', ''),
    ('角色停用/启用', '操作', 'roles:status', ''),
    ('角色删除', '操作', 'roles:delete', ''),
    ('权限新增', '操作', 'permissions:create', ''),
    ('权限编辑', '操作', 'permissions:update', ''),
    ('权限停用/启用', '操作', 'permissions:status', ''),
    ('权限删除', '操作', 'permissions:delete', '');

-- 管理员角色具有所有当前权限；运营角色只管理用户和查看工作台。
INSERT IGNORE INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r
CROSS JOIN sys_permission p
WHERE r.role_code = 'ADMIN';

INSERT IGNORE INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r
JOIN sys_permission p ON p.permission_code IN (
    'dashboard:view', 'users:view', 'users:create', 'users:update', 'users:status'
)
WHERE r.role_code = 'OPERATIONS';

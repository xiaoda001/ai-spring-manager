-- IF NOT EXISTS 让应用重启时可以重复检查表结构，不会重复创建同一张表。
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    display_name VARCHAR(80) NOT NULL,
    username VARCHAR(80) NOT NULL UNIQUE,
    email VARCHAR(190) NOT NULL,
    role_name VARCHAR(80) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- INSERT IGNORE 让种子数据可重复执行；已存在的登录账号不会被覆盖。
INSERT IGNORE INTO sys_user (id, display_name, username, email, role_name, enabled, created_at) VALUES
    (1, '林晓', 'lin.xiao', 'lin.xiao@example.com', '系统管理员', TRUE, '2026-08-12 09:00:00'),
    (2, '陈晨', 'chen.chen', 'chen.chen@example.com', '运营专员', TRUE, '2026-09-03 09:00:00'),
    (3, '许明', 'xu.ming', 'xu.ming@example.com', '内容编辑', TRUE, '2026-09-18 09:00:00'),
    (4, '周一帆', 'zhou.yifan', 'zhou.yifan@example.com', '访客', FALSE, '2026-10-02 09:00:00'),
    (5, '陈雨', 'chen.yu', 'chen.yu@example.com', '运营专员', TRUE, '2026-10-19 09:00:00');

-- 登录凭据独立存放；这里只保存 BCrypt 摘要，账号密码不会进入用户列表接口。
CREATE TABLE IF NOT EXISTS sys_user_credential (
    user_id BIGINT NOT NULL PRIMARY KEY,
    password_hash VARCHAR(100) NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_credential_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(80) NOT NULL UNIQUE,
    role_code VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL DEFAULT '',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    permission_name VARCHAR(80) NOT NULL,
    permission_type VARCHAR(20) NOT NULL,
    permission_code VARCHAR(100) NOT NULL UNIQUE,
    route_path VARCHAR(190) NOT NULL DEFAULT '',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sys_role_permission (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_role_permission_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE,
    CONSTRAINT fk_role_permission_permission FOREIGN KEY (permission_id) REFERENCES sys_permission(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS sys_audit_log (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    operator_name VARCHAR(80) NOT NULL,
    operator_account VARCHAR(80) NOT NULL,
    action_name VARCHAR(100) NOT NULL,
    target_name VARCHAR(190) NOT NULL,
    detail VARCHAR(500) NOT NULL DEFAULT '',
    ip_address VARCHAR(45) NOT NULL DEFAULT '—',
    result_name VARCHAR(20) NOT NULL DEFAULT '成功',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_created_at (created_at)
);

INSERT IGNORE INTO sys_role (id, role_name, role_code, description) VALUES
    (1, '系统管理员', 'ADMIN', '拥有全部系统管理权限'),
    (2, '运营专员', 'OPERATIONS', '管理用户和查看业务数据'),
    (3, '内容编辑', 'EDITOR', '管理内容及相关分类'),
    (4, '访客', 'VIEWER', '只读查看工作台数据');

INSERT IGNORE INTO sys_permission (id, permission_name, permission_type, permission_code, route_path) VALUES
    (1, '工作台', '菜单', 'dashboard:view', '/dashboard'),
    (2, '用户管理', '菜单', 'users:view', '/users'),
    (3, '用户新增', '操作', 'users:create', ''),
    (4, '用户编辑', '操作', 'users:update', ''),
    (5, '角色管理', '菜单', 'roles:view', '/roles'),
    (6, '权限菜单', '菜单', 'permissions:view', '/permissions'),
    (7, '操作日志', '菜单', 'logs:view', '/logs');

INSERT IGNORE INTO sys_role_permission (role_id, permission_id)
    SELECT 1, id FROM sys_permission;
INSERT IGNORE INTO sys_role_permission (role_id, permission_id)
    SELECT 2, id FROM sys_permission WHERE permission_code IN ('dashboard:view', 'users:view', 'users:create', 'users:update');
INSERT IGNORE INTO sys_role_permission (role_id, permission_id)
    SELECT 3, id FROM sys_permission WHERE permission_code IN ('dashboard:view');
INSERT IGNORE INTO sys_role_permission (role_id, permission_id)
    SELECT 4, id FROM sys_permission WHERE permission_code IN ('dashboard:view');

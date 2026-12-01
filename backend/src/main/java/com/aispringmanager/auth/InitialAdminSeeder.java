package com.aispringmanager.auth;

import com.aispringmanager.user.UserMapper;
import com.aispringmanager.user.UserRecord;
import com.aispringmanager.user.UserRoleMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class InitialAdminSeeder implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(InitialAdminSeeder.class);

    private final AuthMapper authMapper;
    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final String account;
    private final String password;

    public InitialAdminSeeder(
            AuthMapper authMapper,
            UserMapper userMapper,
            UserRoleMapper userRoleMapper,
            PasswordEncoder passwordEncoder,
            @Value("${app.security.initial-admin-account}") String account,
            @Value("${app.security.initial-admin-password}") String password) {
        this.authMapper = authMapper;
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.passwordEncoder = passwordEncoder;
        this.account = account;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        // 只有本机明确配置初始密码时才创建凭据；重启不会重置已设定的密码。
        if (password.isBlank()) {
            LOGGER.warn("未配置初始管理员密码，跳过登录凭据初始化；请检查根目录 .env 中的 INITIAL_ADMIN_PASSWORD");
            return;
        }
        Long userId = authMapper.findUserIdByAccount(account);
        if (userId == null) {
            UserRecord admin = new UserRecord();
            admin.setDisplayName("系统管理员");
            admin.setUsername(account);
            admin.setEmail(account + "@local.invalid");
            admin.setRoleName("系统管理员");
            userMapper.insert(admin);
            userId = admin.getId();
        }
        Long adminRoleId = userRoleMapper.findAdminRoleId();
        if (adminRoleId == null) {
            throw new IllegalStateException("数据库缺少 ADMIN 内置角色");
        }
        boolean alreadyAdministrator = userRoleMapper.findRoles(userId).stream()
                .anyMatch(role -> role.id() == adminRoleId);
        if (!alreadyAdministrator) {
            userRoleMapper.addRole(userId, adminRoleId);
            userMapper.updatePrimaryRoleName(userId, userRoleMapper.findRoleName(adminRoleId));
        }
        if (authMapper.countCredential(userId) == 0) {
            authMapper.insertCredential(userId, passwordEncoder.encode(password));
            LOGGER.info("已为账号 {} 初始化登录凭据", account);
        } else {
            LOGGER.info("账号 {} 已有登录凭据，本次启动不修改密码", account);
        }
    }
}

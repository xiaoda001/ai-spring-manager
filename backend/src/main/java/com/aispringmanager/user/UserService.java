package com.aispringmanager.user;

import com.aispringmanager.audit.AuditLogService;
import com.aispringmanager.auth.AuthService;
import com.aispringmanager.security.PermissionAuthorization;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final AuditLogService auditLogService;
    private final AuthService authService;
    private final PermissionAuthorization permissionAuthorization;

    public UserService(UserMapper userMapper, UserRoleMapper userRoleMapper,
            AuditLogService auditLogService, AuthService authService,
            PermissionAuthorization permissionAuthorization) {
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.auditLogService = auditLogService;
        this.authService = authService;
        this.permissionAuthorization = permissionAuthorization;
    }

    public List<UserResponse> findAll() {
        return userMapper.findAll().stream().map(this::toResponse).toList();
    }

    public List<UserRoleOptionResponse> findEnabledRoleOptions() {
        return userRoleMapper.findEnabledRoles().stream()
                .map(role -> new UserRoleOptionResponse(role.id(), role.name()))
                .toList();
    }

    @Transactional
    public UserResponse create(UserCreateRequest request) {
        // 用户名是登录账号，必须唯一；冲突转换为 HTTP 409，便于前端显示。
        if (userMapper.countByUsername(request.account()) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "登录账号已存在");
        }
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "初始密码过长，请缩短后再试");
        }
        List<Long> roleIds = validateRoleIds(request.roleIds());
        UserRecord user = fromRequest(request, roleIds);
        userMapper.insert(user);
        replaceRoles(user.getId(), roleIds);
        // 用户资料和密码摘要在同一事务中保存，避免出现不能登录的半成品账号。
        authService.createCredential(user.getId(), request.password());
        auditLogService.record("新增用户", request.name(), "创建用户账号 " + request.account());
        return toResponse(userMapper.findById(user.getId()));
    }

    @Transactional
    public UserResponse update(long id, UserRequest request, Authentication authentication) {
        UserRecord user = getRequired(id);
        if (!user.getUsername().equals(request.account()) && userMapper.countByUsername(request.account()) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "登录账号已存在");
        }
        user.setDisplayName(request.name());
        user.setUsername(request.account());
        user.setEmail(request.email());
        List<Long> existingRoleIds = userRoleMapper.findRoles(id).stream()
                .map(UserRoleMapper.AssignedRole::id)
                .toList();
        List<Long> requestedRoleIds = request.roleIds().stream().distinct().toList();
        boolean rolesChanged = !new HashSet<>(existingRoleIds).equals(new HashSet<>(requestedRoleIds));
        if (rolesChanged) {
            if (!permissionAuthorization.has(authentication, "users:assign-roles")) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "没有分配用户角色的权限");
            }
            List<Long> roleIds = validateRoleIds(requestedRoleIds);
            user.setRoleName(userRoleMapper.findRoleName(roleIds.get(0)));
            replaceRoles(id, roleIds);
        }
        userMapper.update(user);
        auditLogService.record("编辑用户", request.name(), "更新用户账号 " + request.account());
        return toResponse(userMapper.findById(id));
    }

    public UserResponse updateStatus(long id, boolean enabled) {
        getRequired(id);
        userMapper.updateStatus(id, enabled);
        auditLogService.record(enabled ? "启用用户" : "停用用户", getRequired(id).getDisplayName(),
                "更新用户账号状态");
        return toResponse(getRequired(id));
    }

    @Transactional
    public void delete(long id) {
        UserRecord user = getRequired(id);
        userMapper.deleteById(id);
        auditLogService.record("删除用户", user.getDisplayName(), "删除用户账号 " + user.getUsername());
    }

    private UserRecord getRequired(long id) {
        UserRecord user = userMapper.findById(id);
        if (user == null) {
            // 把“记录不存在”作为 404 返回，避免空对象继续传到后续逻辑。
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到该用户");
        }
        return user;
    }

    private UserRecord fromRequest(UserCreateRequest request, List<Long> roleIds) {
        UserRecord user = new UserRecord();
        user.setDisplayName(request.name());
        user.setUsername(request.account());
        user.setEmail(request.email());
        user.setRoleName(userRoleMapper.findRoleName(roleIds.get(0)));
        user.setEnabled(true);
        return user;
    }

    private List<Long> validateRoleIds(List<Long> requestedRoleIds) {
        List<Long> roleIds = requestedRoleIds.stream().distinct().toList();
        if (roleIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "用户至少需要分配一个启用角色");
        }
        if (!userRoleMapper.findEnabledRoleIds().containsAll(roleIds)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "只能分配已启用的角色");
        }
        return roleIds;
    }

    private void replaceRoles(long userId, List<Long> roleIds) {
        userRoleMapper.deleteRoles(userId);
        for (Long roleId : roleIds) {
            userRoleMapper.addRole(userId, roleId);
        }
        userMapper.updatePrimaryRoleName(userId, userRoleMapper.findRoleName(roleIds.get(0)));
    }

    private UserResponse toResponse(UserRecord user) {
        return UserResponse.from(user, userRoleMapper.findRoles(user.getId()));
    }
}

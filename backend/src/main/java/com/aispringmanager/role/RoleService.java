package com.aispringmanager.role;

import com.aispringmanager.audit.AuditLogService;
import com.aispringmanager.permission.PermissionMapper;
import com.aispringmanager.security.PermissionAuthorization;
import java.util.HashSet;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RoleService {

    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final AuditLogService auditLogService;
    private final PermissionAuthorization permissionAuthorization;

    public RoleService(RoleMapper roleMapper, PermissionMapper permissionMapper, AuditLogService auditLogService,
            PermissionAuthorization permissionAuthorization) {
        this.roleMapper = roleMapper;
        this.permissionMapper = permissionMapper;
        this.auditLogService = auditLogService;
        this.permissionAuthorization = permissionAuthorization;
    }

    public List<RoleResponse> findAll() {
        return roleMapper.findAll().stream().map(this::withPermissions).toList();
    }

    public List<RolePermissionOptionResponse> findPermissionOptions() {
        return permissionMapper.findAllOptions().stream()
                .map(permission -> new RolePermissionOptionResponse(
                        permission.id(), permission.name(), permission.code(), permission.enabled()))
                .toList();
    }

    @Transactional
    public RoleResponse create(RoleRequest request, Authentication authentication) {
        if (roleMapper.countByName(request.name()) > 0 || roleMapper.countByCode(request.code()) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "角色名称或编码已存在");
        }
        List<Long> requestedPermissionIds = request.permissionIds() == null
                ? List.of()
                : request.permissionIds().stream().distinct().toList();
        requirePermissionAssignmentAccess(authentication, requestedPermissionIds, List.of());
        RoleMapper.RoleRow role = fromRequest(request);
        roleMapper.insert(role);
        savePermissions(role.getId(), requestedPermissionIds);
        auditLogService.record("新增角色", request.name(), "创建角色 " + request.code());
        return findRequired(role.getId());
    }

    @Transactional
    public RoleResponse update(long id, RoleRequest request, Authentication authentication) {
        RoleResponse existing = findRequired(id);
        if (existing.builtIn()
                && (!existing.name().equals(request.name().trim())
                || !existing.code().equals(request.code().trim().toUpperCase()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "内置角色的名称和编码不能修改");
        }
        if (roleMapper.countOtherByName(id, request.name()) > 0
                || roleMapper.countOtherByCode(id, request.code()) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "角色名称或编码已存在");
        }
        RoleMapper.RoleRow role = fromRequest(request);
        role.setId(id);
        roleMapper.update(role);
        if (!existing.name().equals(request.name().trim())) {
            roleMapper.updateUserRoleNames(existing.name(), request.name().trim());
        }
        if (request.permissionIds() != null) {
            List<Long> requestedPermissionIds = request.permissionIds().stream().distinct().toList();
            requirePermissionAssignmentAccess(authentication, requestedPermissionIds, existing.permissionIds());
            if (!sameIds(requestedPermissionIds, existing.permissionIds())) {
                savePermissions(id, requestedPermissionIds);
            }
        }
        auditLogService.record("更新角色", request.name(), "更新角色信息和权限");
        return findRequired(id);
    }

    @Transactional
    public RoleResponse toggleStatus(long id) {
        RoleResponse role = findRequired(id);
        if (role.builtIn()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "内置角色不能停用");
        }
        roleMapper.toggleStatus(id);
        auditLogService.record(role.enabled() ? "停用角色" : "启用角色", role.name(), "更新角色状态");
        return findRequired(id);
    }

    @Transactional
    public void delete(long id) {
        RoleResponse role = findRequired(id);
        if (role.builtIn()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "内置角色不能删除");
        }
        if (roleMapper.countMembers(id) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "该角色仍有成员，请先调整成员角色");
        }
        roleMapper.delete(id);
        auditLogService.record("删除角色", role.name(), "删除角色 " + role.code());
    }

    private void savePermissions(long roleId, List<Long> permissionIds) {
        RoleSummary role = roleMapper.findById(roleId);
        List<Long> permissionIdsToSave;
        if (role != null && "ADMIN".equals(role.code())) {
            // 管理员始终拥有全部已启用权限，避免把系统锁在无法管理权限的状态。
            permissionIdsToSave = permissionMapper.findAllIds();
        } else {
            permissionIdsToSave = permissionIds == null ? List.of() : permissionIds.stream().distinct().toList();
            if (!permissionIdsToSave.isEmpty()
                    && !permissionMapper.findExistingIds(permissionIdsToSave).containsAll(permissionIdsToSave)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "分配的权限中包含不存在的权限");
            }
        }
        roleMapper.deletePermissions(roleId);
        for (Long permissionId : permissionIdsToSave) {
            roleMapper.addPermission(roleId, permissionId);
        }
    }

    private void requirePermissionAssignmentAccess(Authentication authentication,
            List<Long> requestedPermissionIds, List<Long> currentPermissionIds) {
        if (!sameIds(requestedPermissionIds, currentPermissionIds)
                && !permissionAuthorization.has(authentication, "roles:assign-permissions")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "没有分配角色权限的权限");
        }
    }

    private boolean sameIds(List<Long> firstIds, List<Long> secondIds) {
        return new HashSet<>(firstIds).equals(new HashSet<>(secondIds));
    }

    private RoleResponse withPermissions(RoleSummary role) {
        return new RoleResponse(role.id(), role.name(), role.code(), role.description(), role.members(),
                role.permissions(), role.enabled(), role.builtIn(), roleMapper.findPermissionIds(role.id()));
    }

    private RoleResponse findRequired(long id) {
        RoleSummary role = roleMapper.findById(id);
        if (role == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到该角色");
        }
        return withPermissions(role);
    }

    private RoleMapper.RoleRow fromRequest(RoleRequest request) {
        RoleMapper.RoleRow role = new RoleMapper.RoleRow();
        role.setName(request.name().trim());
        role.setCode(request.code().trim().toUpperCase());
        role.setDescription(request.description() == null ? "" : request.description().trim());
        return role;
    }
}

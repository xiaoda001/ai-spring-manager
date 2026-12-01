package com.aispringmanager.permission;

import com.aispringmanager.audit.AuditLogService;
import com.aispringmanager.role.RoleMapper;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PermissionService {

    private final PermissionMapper permissionMapper;
    private final RoleMapper roleMapper;
    private final AuditLogService auditLogService;

    public PermissionService(PermissionMapper permissionMapper, RoleMapper roleMapper, AuditLogService auditLogService) {
        this.permissionMapper = permissionMapper;
        this.roleMapper = roleMapper;
        this.auditLogService = auditLogService;
    }

    public List<PermissionResponse> findAll() { return permissionMapper.findAll(); }

    @Transactional
    public PermissionResponse create(PermissionRequest request) {
        if (permissionMapper.countByCode(request.code()) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "权限标识已存在");
        }
        PermissionMapper.PermissionRow row = fromRequest(request);
        permissionMapper.insert(row);
        Long adminRoleId = roleMapper.findAdminRoleId();
        if (adminRoleId != null) {
            roleMapper.addPermission(adminRoleId, row.getId());
        }
        auditLogService.record("新增权限", request.name(), "创建权限 " + request.code());
        return findRequired(row.getId());
    }

    @Transactional
    public PermissionResponse update(long id, PermissionRequest request) {
        PermissionResponse existing = findRequired(id);
        if (existing.builtIn()
                && (!existing.code().equals(request.code().trim())
                || !existing.type().equals(request.type())
                || !existing.route().equals(request.route() == null ? "" : request.route().trim()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "系统内置权限的标识、类型和路由不能修改");
        }
        if (permissionMapper.countOtherByCode(id, request.code()) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "权限标识已存在");
        }
        PermissionMapper.PermissionRow row = fromRequest(request);
        row.setId(id);
        permissionMapper.update(row);
        auditLogService.record("更新权限", request.name(), "更新权限 " + request.code());
        return findRequired(id);
    }

    @Transactional
    public PermissionResponse toggleStatus(long id) {
        PermissionResponse permission = findRequired(id);
        if (permission.builtIn()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "系统内置权限不能停用；请通过角色授权控制访问");
        }
        permissionMapper.toggleStatus(id);
        auditLogService.record(permission.enabled() ? "停用权限" : "启用权限", permission.name(),
                "更新权限状态");
        return findRequired(id);
    }

    @Transactional
    public void delete(long id) {
        PermissionResponse permission = findRequired(id);
        if (permission.builtIn()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "系统内置权限不能删除；可以停用该权限");
        }
        permissionMapper.delete(id);
        auditLogService.record("删除权限", permission.name(), "删除权限 " + permission.code());
    }

    private PermissionResponse findRequired(long id) {
        PermissionResponse permission = permissionMapper.findById(id);
        if (permission == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到该权限");
        }
        return permission;
    }

    private PermissionMapper.PermissionRow fromRequest(PermissionRequest request) {
        PermissionMapper.PermissionRow row = new PermissionMapper.PermissionRow();
        row.setName(request.name().trim());
        row.setType(request.type());
        row.setCode(request.code().trim());
        row.setRoute(request.route() == null ? "" : request.route().trim());
        return row;
    }
}

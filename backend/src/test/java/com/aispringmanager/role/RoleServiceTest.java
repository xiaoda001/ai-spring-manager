package com.aispringmanager.role;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aispringmanager.audit.AuditLogService;
import com.aispringmanager.permission.PermissionMapper;
import com.aispringmanager.security.PermissionAuthorization;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

class RoleServiceTest {

    private RoleMapper roleMapper;
    private PermissionMapper permissionMapper;
    private AuditLogService auditLogService;
    private PermissionAuthorization permissionAuthorization;
    private RoleService roleService;

    @BeforeEach
    void setUp() {
        roleMapper = org.mockito.Mockito.mock(RoleMapper.class);
        permissionMapper = org.mockito.Mockito.mock(PermissionMapper.class);
        auditLogService = org.mockito.Mockito.mock(AuditLogService.class);
        permissionAuthorization = org.mockito.Mockito.mock(PermissionAuthorization.class);
        roleService = new RoleService(roleMapper, permissionMapper, auditLogService, permissionAuthorization);
    }

    @Test
    void createWithPermissionsRequiresPermissionAssignmentAccess() {
        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);
        when(roleMapper.countByName("Operator")).thenReturn(0);
        when(roleMapper.countByCode("OPERATOR")).thenReturn(0);
        when(permissionAuthorization.has(authentication, "roles:assign-permissions")).thenReturn(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> roleService.create(new RoleRequest("Operator", "OPERATOR", "", List.of(10L)),
                        authentication));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(roleMapper, never()).insert(any(RoleMapper.RoleRow.class));
        verify(roleMapper, never()).addPermission(2L, 10L);
    }

    @Test
    void updateWithChangedPermissionsIsDeniedWithoutChangingRolePermissions() {
        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);
        when(roleMapper.findById(2L)).thenReturn(roleSummary(2L, "OPERATOR"));
        when(roleMapper.findPermissionIds(2L)).thenReturn(List.of(10L));
        when(roleMapper.countOtherByName(2L, "Operator")).thenReturn(0);
        when(roleMapper.countOtherByCode(2L, "OPERATOR")).thenReturn(0);
        when(permissionAuthorization.has(authentication, "roles:assign-permissions")).thenReturn(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> roleService.update(2L,
                        new RoleRequest("Operator", "OPERATOR", "Updated", List.of(11L)), authentication));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(roleMapper).update(any(RoleMapper.RoleRow.class));
        verify(roleMapper, never()).deletePermissions(2L);
        verify(roleMapper, never()).addPermission(2L, 11L);
    }

    @Test
    void updateWithSamePermissionSetDoesNotRequireAssignmentAccess() {
        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);
        when(roleMapper.findById(2L)).thenReturn(roleSummary(2L, "OPERATOR"));
        when(roleMapper.findPermissionIds(2L)).thenReturn(List.of(10L, 11L));
        when(roleMapper.countOtherByName(2L, "Operator")).thenReturn(0);
        when(roleMapper.countOtherByCode(2L, "OPERATOR")).thenReturn(0);

        RoleResponse response = roleService.update(2L,
                new RoleRequest("Operator", "OPERATOR", "Updated", List.of(11L, 10L)), authentication);

        assertEquals(List.of(10L, 11L), response.permissionIds());
        verify(permissionAuthorization, never()).has(any(), any());
        verify(roleMapper, never()).deletePermissions(2L);
        verify(roleMapper, never()).addPermission(2L, 10L);
    }

    @Test
    void updateWithoutPermissionIdsCanEditRoleDetailsWithoutAssignmentAccess() {
        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);
        when(roleMapper.findById(2L)).thenReturn(roleSummary(2L, "OPERATOR"));
        when(roleMapper.findPermissionIds(2L)).thenReturn(List.of(10L));
        when(roleMapper.countOtherByName(2L, "Operator")).thenReturn(0);
        when(roleMapper.countOtherByCode(2L, "OPERATOR")).thenReturn(0);

        RoleResponse response = roleService.update(2L,
                new RoleRequest("Operator", "OPERATOR", "Updated", null), authentication);

        assertEquals(List.of(10L), response.permissionIds());
        verify(permissionAuthorization, never()).has(any(), any());
        verify(roleMapper, never()).deletePermissions(2L);
    }

    private RoleSummary roleSummary(long id, String code) {
        return new RoleSummary(id, "Operator", code, "", 0, 1, true, false);
    }
}

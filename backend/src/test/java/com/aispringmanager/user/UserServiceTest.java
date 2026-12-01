package com.aispringmanager.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aispringmanager.audit.AuditLogService;
import com.aispringmanager.auth.AuthService;
import com.aispringmanager.security.PermissionAuthorization;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

class UserServiceTest {

    private UserMapper userMapper;
    private UserRoleMapper userRoleMapper;
    private AuditLogService auditLogService;
    private AuthService authService;
    private PermissionAuthorization permissionAuthorization;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userMapper = org.mockito.Mockito.mock(UserMapper.class);
        userRoleMapper = org.mockito.Mockito.mock(UserRoleMapper.class);
        auditLogService = org.mockito.Mockito.mock(AuditLogService.class);
        authService = org.mockito.Mockito.mock(AuthService.class);
        permissionAuthorization = org.mockito.Mockito.mock(PermissionAuthorization.class);
        userService = new UserService(userMapper, userRoleMapper, auditLogService, authService,
                permissionAuthorization);
    }

    @Test
    void updateRoleChangeRequiresAssignmentPermission() {
        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);
        when(userMapper.findById(7L)).thenReturn(existingUser());
        when(userRoleMapper.findRoles(7L)).thenReturn(List.of(new UserRoleMapper.AssignedRole(1L, "Operator")));
        when(permissionAuthorization.has(authentication, "users:assign-roles")).thenReturn(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> userService.update(7L, userRequest(List.of(2L)), authentication));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(userMapper, never()).update(any(UserRecord.class));
        verify(userRoleMapper, never()).deleteRoles(7L);
        verify(userRoleMapper, never()).addRole(7L, 2L);
    }

    @Test
    void updateWithoutChangingRolesDoesNotRequireAssignmentPermission() {
        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);
        when(userMapper.findById(7L)).thenReturn(existingUser());
        when(userRoleMapper.findRoles(7L)).thenReturn(List.of(new UserRoleMapper.AssignedRole(1L, "Operator")));

        UserResponse response = userService.update(7L, userRequest(List.of(1L)), authentication);

        assertEquals(List.of(1L), response.roleIds());
        verify(userMapper).update(any(UserRecord.class));
        verify(permissionAuthorization, never()).has(any(), any());
        verify(userRoleMapper, never()).deleteRoles(7L);
    }

    @Test
    void updateRoleChangeWithPermissionCanAssignEnabledRole() {
        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);
        when(userMapper.findById(7L)).thenReturn(existingUser());
        when(userRoleMapper.findRoles(7L))
                .thenReturn(List.of(new UserRoleMapper.AssignedRole(1L, "Operator")))
                .thenReturn(List.of(new UserRoleMapper.AssignedRole(2L, "Auditor")));
        when(permissionAuthorization.has(authentication, "users:assign-roles")).thenReturn(true);
        when(userRoleMapper.findEnabledRoleIds()).thenReturn(List.of(2L));
        when(userRoleMapper.findRoleName(2L)).thenReturn("Auditor");

        UserResponse response = userService.update(7L, userRequest(List.of(2L)), authentication);

        assertEquals(List.of(2L), response.roleIds());
        assertEquals(List.of("Auditor"), response.roles());
        verify(userRoleMapper).deleteRoles(7L);
        verify(userRoleMapper).addRole(7L, 2L);
    }

    @Test
    void updateRejectsDisabledRoleEvenWhenOperatorCanAssignRoles() {
        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);
        when(userMapper.findById(7L)).thenReturn(existingUser());
        when(userRoleMapper.findRoles(7L)).thenReturn(List.of(new UserRoleMapper.AssignedRole(1L, "Operator")));
        when(permissionAuthorization.has(authentication, "users:assign-roles")).thenReturn(true);
        when(userRoleMapper.findEnabledRoleIds()).thenReturn(List.of(1L));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> userService.update(7L, userRequest(List.of(2L)), authentication));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(userRoleMapper, never()).deleteRoles(7L);
        verify(userMapper, never()).update(any(UserRecord.class));
    }

    @Test
    void createRejectsEmptyRoleList() {
        UserCreateRequest request = new UserCreateRequest(
                "Lin Wei", "linwei", "linwei@example.com", List.of(), "password123");
        when(userMapper.countByUsername("linwei")).thenReturn(0);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> userService.create(request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(userMapper, never()).insert(any(UserRecord.class));
        verify(authService, never()).createCredential(7L, "password123");
    }

    private UserRecord existingUser() {
        UserRecord user = new UserRecord();
        user.setId(7L);
        user.setDisplayName("Lin Wei");
        user.setUsername("linwei");
        user.setEmail("linwei@example.com");
        user.setRoleName("Operator");
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.of(2026, 11, 30, 12, 0));
        return user;
    }

    private UserRequest userRequest(List<Long> roleIds) {
        return new UserRequest("Lin Wei Updated", "linwei", "linwei@example.com", roleIds);
    }
}

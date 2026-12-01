package com.aispringmanager.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aispringmanager.role.RoleController;
import com.aispringmanager.role.RolePermissionOptionResponse;
import com.aispringmanager.role.RoleService;
import com.aispringmanager.user.UserController;
import com.aispringmanager.user.UserCreateRequest;
import com.aispringmanager.user.UserResponse;
import com.aispringmanager.user.UserRoleOptionResponse;
import com.aispringmanager.user.UserService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(RbacControllerAuthorizationTest.TestConfiguration.class)
class RbacControllerAuthorizationTest {

    @Autowired
    private AuthorizationMapper authorizationMapper;

    @Autowired
    private RoleController roleController;

    @Autowired
    private RoleService roleService;

    @Autowired
    private UserController userController;

    @Autowired
    private UserService userService;

    @AfterEach
    void clearTestState() {
        SecurityContextHolder.clearContext();
        reset(authorizationMapper, roleService, userService);
    }

    @Test
    void rolePermissionOptionsAreDeniedWithoutAssignmentPermission() {
        authenticateUser();
        when(authorizationMapper.countUserPermission(12L, "roles:assign-permissions")).thenReturn(0);

        assertThrows(AccessDeniedException.class, () -> roleController.findAssignablePermissions());

        verify(roleService, never()).findPermissionOptions();
    }

    @Test
    void rolePermissionOptionsAreReturnedWithAssignmentPermission() {
        authenticateUser();
        when(authorizationMapper.countUserPermission(12L, "roles:assign-permissions")).thenReturn(1);
        when(roleService.findPermissionOptions()).thenReturn(List.of(
                new RolePermissionOptionResponse(3L, "查看用户", "users:view", true)));

        List<RolePermissionOptionResponse> response = roleController.findAssignablePermissions();

        assertEquals(1, response.size());
        assertEquals("users:view", response.get(0).code());
        verify(roleService).findPermissionOptions();
    }

    @Test
    void userRoleOptionsAreDeniedWithoutAssignmentPermission() {
        authenticateUser();
        when(authorizationMapper.countUserPermission(12L, "users:assign-roles")).thenReturn(0);

        assertThrows(AccessDeniedException.class, () -> userController.findAssignableRoles());

        verify(userService, never()).findEnabledRoleOptions();
    }

    @Test
    void userRoleOptionsAreReturnedWithAssignmentPermission() {
        authenticateUser();
        when(authorizationMapper.countUserPermission(12L, "users:assign-roles")).thenReturn(1);
        when(userService.findEnabledRoleOptions()).thenReturn(List.of(new UserRoleOptionResponse(2L, "Operator")));

        List<UserRoleOptionResponse> response = userController.findAssignableRoles();

        assertEquals(2L, response.get(0).id());
        verify(userService).findEnabledRoleOptions();
    }

    @Test
    void userCreationIsDeniedWhenRoleAssignmentPermissionIsMissing() {
        authenticateUser();
        when(authorizationMapper.countUserPermission(12L, "users:create")).thenReturn(1);
        when(authorizationMapper.countUserPermission(12L, "users:assign-roles")).thenReturn(0);

        assertThrows(AccessDeniedException.class, () -> userController.create(validCreateRequest()));

        verify(userService, never()).create(validCreateRequest());
    }

    @Test
    void userCreationIsDeniedWhenCreatePermissionIsMissing() {
        authenticateUser();
        when(authorizationMapper.countUserPermission(12L, "users:create")).thenReturn(0);
        when(authorizationMapper.countUserPermission(12L, "users:assign-roles")).thenReturn(1);

        assertThrows(AccessDeniedException.class, () -> userController.create(validCreateRequest()));

        verify(userService, never()).create(validCreateRequest());
    }

    @Test
    void userCreationIsAllowedOnlyWhenBothRequiredPermissionsExist() {
        authenticateUser();
        when(authorizationMapper.countUserPermission(12L, "users:create")).thenReturn(1);
        when(authorizationMapper.countUserPermission(12L, "users:assign-roles")).thenReturn(1);
        UserCreateRequest request = validCreateRequest();
        when(userService.create(request)).thenReturn(new UserResponse(
                21L, "Lin Wei", "linwei", "linwei@example.com", List.of(1L), List.of("ADMIN"), true,
                LocalDateTime.of(2026, 11, 30, 12, 0)));

        UserResponse response = userController.create(request);

        assertEquals(21L, response.id());
        verify(userService).create(request);
    }

    private void authenticateUser() {
        when(authorizationMapper.countEnabledUser(12L)).thenReturn(1);
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new TestingAuthenticationToken("12", null, "ROLE_USER"));
        SecurityContextHolder.setContext(context);
    }

    private UserCreateRequest validCreateRequest() {
        return new UserCreateRequest("Lin Wei", "linwei", "linwei@example.com", List.of(1L), "password123");
    }

    @Configuration
    @EnableMethodSecurity
    static class TestConfiguration {

        @Bean
        AuthorizationMapper authorizationMapper() {
            return mock(AuthorizationMapper.class);
        }

        @Bean
        PermissionAuthorization permissionAuthorization(AuthorizationMapper authorizationMapper) {
            return new PermissionAuthorization(authorizationMapper);
        }

        @Bean
        RoleService roleService() {
            return mock(RoleService.class);
        }

        @Bean
        RoleController roleController(RoleService roleService) {
            return new RoleController(roleService);
        }

        @Bean
        UserService userService() {
            return mock(UserService.class);
        }

        @Bean
        UserController userController(UserService userService) {
            return new UserController(userService);
        }
    }
}

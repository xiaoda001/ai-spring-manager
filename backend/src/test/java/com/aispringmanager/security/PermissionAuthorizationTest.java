package com.aispringmanager.security;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.aispringmanager.dashboard.DashboardController;
import com.aispringmanager.dashboard.DashboardService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.web.server.ResponseStatusException;

@SpringJUnitConfig(PermissionAuthorizationTest.TestConfiguration.class)
class PermissionAuthorizationTest {

    @Autowired
    private DashboardController dashboardController;

    @Autowired
    private AuthorizationMapper authorizationMapper;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void userWithPermissionCanCallProtectedEndpoint() {
        setAuthenticatedUser(7);
        when(authorizationMapper.countEnabledUser(7)).thenReturn(1);
        when(authorizationMapper.countUserPermission(7, "dashboard:view")).thenReturn(1);

        assertDoesNotThrow(() -> dashboardController.summary(
                SecurityContextHolder.getContext().getAuthentication()));
    }

    @Test
    void authenticatedUserWithoutPermissionIsDenied() {
        setAuthenticatedUser(7);
        when(authorizationMapper.countEnabledUser(7)).thenReturn(1);
        when(authorizationMapper.countUserPermission(7, "dashboard:view")).thenReturn(0);

        assertThrows(AccessDeniedException.class, () -> dashboardController.summary(
                SecurityContextHolder.getContext().getAuthentication()));
    }

    @Test
    void disabledUserIsRejectedAsUnauthenticated() {
        setAuthenticatedUser(7);
        when(authorizationMapper.countEnabledUser(7)).thenReturn(0);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> dashboardController.summary(SecurityContextHolder.getContext().getAuthentication()));
        org.junit.jupiter.api.Assertions.assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
    }

    private void setAuthenticatedUser(long userId) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new TestingAuthenticationToken(Long.toString(userId), null, "ROLE_USER"));
        SecurityContextHolder.setContext(context);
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
        DashboardService dashboardService() {
            return mock(DashboardService.class);
        }

        @Bean
        DashboardController dashboardController(DashboardService dashboardService,
                PermissionAuthorization permissionAuthorization) {
            return new DashboardController(dashboardService, permissionAuthorization);
        }
    }
}

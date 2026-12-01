package com.aispringmanager.dashboard;

import com.aispringmanager.security.PermissionAuthorization;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final PermissionAuthorization permissionAuthorization;

    public DashboardController(DashboardService dashboardService, PermissionAuthorization permissionAuthorization) {
        this.dashboardService = dashboardService;
        this.permissionAuthorization = permissionAuthorization;
    }

    @GetMapping("/summary")
    @PreAuthorize("@permissionAuthorization.has(authentication, 'dashboard:view')")
    public DashboardSummary summary(Authentication authentication) {
        boolean canViewLogs = permissionAuthorization.has(authentication, "logs:view");
        boolean canViewRoles = permissionAuthorization.has(authentication, "roles:view");
        return dashboardService.getSummary(canViewLogs, canViewRoles);
    }
}

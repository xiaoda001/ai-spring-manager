package com.aispringmanager.dashboard;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DashboardService {

    private final DashboardMapper dashboardMapper;

    public DashboardService(DashboardMapper dashboardMapper) {
        this.dashboardMapper = dashboardMapper;
    }

    public DashboardSummary getSummary(boolean canViewLogs, boolean canViewRoles) {
        return new DashboardSummary(
                dashboardMapper.countUsers(),
                dashboardMapper.countRoles(),
                dashboardMapper.countPermissions(),
                dashboardMapper.countTodayLogins(),
                canViewLogs ? dashboardMapper.findRecentActivities() : List.of(),
                canViewRoles ? dashboardMapper.findRoleDistribution() : List.of());
    }
}

package com.aispringmanager.dashboard;

import java.util.List;

/** 工作台展示所需的实时统计数据。 */
public record DashboardSummary(
        long userCount,
        long roleCount,
        long permissionCount,
        long todayLoginCount,
        List<DashboardActivity> recentActivities,
        List<RoleDistribution> roleDistribution) {

    public record DashboardActivity(
            String operator,
            String action,
            String target,
            String time,
            String result) {
    }

    public record RoleDistribution(String name, long count) {
    }
}

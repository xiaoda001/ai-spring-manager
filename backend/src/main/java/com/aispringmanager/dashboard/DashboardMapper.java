package com.aispringmanager.dashboard;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DashboardMapper {

    @Select("SELECT COUNT(*) FROM sys_user")
    long countUsers();

    @Select("SELECT COUNT(*) FROM sys_role")
    long countRoles();

    @Select("SELECT COUNT(*) FROM sys_permission")
    long countPermissions();

    // 登录日志只在成功验证密码后写入，因此这里统计的都是成功登录。
    @Select("SELECT COUNT(*) FROM sys_audit_log WHERE action_name = '用户登录' AND result_name = '成功' AND created_at >= CURDATE() AND created_at < DATE_ADD(CURDATE(), INTERVAL 1 DAY)")
    long countTodayLogins();

    @Select("""
            SELECT operator_name AS operator, action_name AS action, target_name AS target,
                   DATE_FORMAT(created_at, '%H:%i') AS time, result_name AS result
            FROM sys_audit_log
            ORDER BY created_at DESC, id DESC
            LIMIT 4
            """)
    List<DashboardSummary.DashboardActivity> findRecentActivities();

    @Select("""
            SELECT r.role_name AS name, COUNT(ur.user_id) AS count
            FROM sys_role r
            LEFT JOIN sys_user_role ur ON ur.role_id = r.id
            GROUP BY r.id, r.role_name
            ORDER BY count DESC, r.id
            LIMIT 5
            """)
    List<DashboardSummary.RoleDistribution> findRoleDistribution();
}

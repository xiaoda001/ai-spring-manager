package com.aispringmanager.audit;

import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AuditLogMapper {

    @Insert("""
            INSERT INTO sys_audit_log (operator_name, operator_account, action_name, target_name, detail, ip_address)
            VALUES (#{operatorName}, #{operatorAccount}, #{actionName}, #{targetName}, #{detail}, #{ipAddress})
            """)
    void insert(@Param("operatorName") String operatorName,
            @Param("operatorAccount") String operatorAccount,
            @Param("actionName") String actionName,
            @Param("targetName") String targetName,
            @Param("detail") String detail,
            @Param("ipAddress") String ipAddress);

    @Select("""
            <script>
            SELECT id, operator_name AS operatorName, operator_account AS operatorAccount,
                   action_name AS actionName, target_name AS targetName, detail,
                   ip_address AS ipAddress,
                   DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS createdAt,
                   result_name AS resultName
            FROM sys_audit_log
            WHERE 1 = 1
            <if test="keyword != null and keyword != ''">
              AND CONCAT(operator_name, ' ', operator_account, ' ', action_name, ' ', target_name, ' ', detail)
                  LIKE CONCAT('%', #{keyword}, '%')
            </if>
            <if test="result != null and result != ''">
              AND result_name = #{result}
            </if>
            <if test="startDate != null and startDate != ''">
              AND created_at &gt;= CONCAT(#{startDate}, ' 00:00:00')
            </if>
            <if test="endDate != null and endDate != ''">
              AND created_at &lt; DATE_ADD(CONCAT(#{endDate}, ' 00:00:00'), INTERVAL 1 DAY)
            </if>
            ORDER BY created_at DESC, id DESC
            LIMIT #{limit} OFFSET #{offset}
            </script>
            """)
    List<AuditLogRecord> findPage(@Param("keyword") String keyword, @Param("result") String result,
            @Param("startDate") String startDate, @Param("endDate") String endDate,
            @Param("limit") int limit, @Param("offset") long offset);

    @Select("""
            <script>
            SELECT COUNT(*) FROM sys_audit_log
            WHERE 1 = 1
            <if test="keyword != null and keyword != ''">
              AND CONCAT(operator_name, ' ', operator_account, ' ', action_name, ' ', target_name, ' ', detail)
                  LIKE CONCAT('%', #{keyword}, '%')
            </if>
            <if test="result != null and result != ''">
              AND result_name = #{result}
            </if>
            <if test="startDate != null and startDate != ''">
              AND created_at &gt;= CONCAT(#{startDate}, ' 00:00:00')
            </if>
            <if test="endDate != null and endDate != ''">
              AND created_at &lt; DATE_ADD(CONCAT(#{endDate}, ' 00:00:00'), INTERVAL 1 DAY)
            </if>
            </script>
            """)
    long count(@Param("keyword") String keyword, @Param("result") String result,
            @Param("startDate") String startDate, @Param("endDate") String endDate);
}

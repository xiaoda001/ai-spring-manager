package com.aispringmanager.user;

import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserRoleMapper {

    @Select("""
            SELECT r.id, r.role_name AS name
            FROM sys_user_role ur
            JOIN sys_role r ON r.id = ur.role_id
            WHERE ur.user_id = #{userId}
            ORDER BY r.id
            """)
    List<AssignedRole> findRoles(long userId);

    @Select("SELECT id, role_name AS name FROM sys_role WHERE enabled = TRUE ORDER BY id")
    List<AssignedRole> findEnabledRoles();

    @Select("SELECT id FROM sys_role WHERE enabled = TRUE")
    List<Long> findEnabledRoleIds();

    @Select("SELECT role_name FROM sys_role WHERE id = #{roleId}")
    String findRoleName(long roleId);

    @Select("SELECT id FROM sys_role WHERE role_code = 'ADMIN'")
    Long findAdminRoleId();

    @Delete("DELETE FROM sys_user_role WHERE user_id = #{userId}")
    void deleteRoles(long userId);

    @Insert("INSERT INTO sys_user_role (user_id, role_id) VALUES (#{userId}, #{roleId})")
    void addRole(@Param("userId") long userId, @Param("roleId") long roleId);

    record AssignedRole(long id, String name) {
    }
}

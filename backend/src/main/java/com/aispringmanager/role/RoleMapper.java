package com.aispringmanager.role;

import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface RoleMapper {

    @Select("""
            SELECT r.id, r.role_name AS name, r.role_code AS code, r.description, r.enabled,
                   r.is_builtin AS builtIn,
                   (SELECT COUNT(*) FROM sys_user_role ur WHERE ur.role_id = r.id) AS members,
                   (SELECT COUNT(*) FROM sys_role_permission rp WHERE rp.role_id = r.id) AS permissions
            FROM sys_role r ORDER BY r.id
            """)
    List<RoleSummary> findAll();

    @Select("SELECT id, role_name AS name, role_code AS code, description, enabled, is_builtin AS builtIn, 0 AS members, 0 AS permissions FROM sys_role WHERE id = #{id}")
    RoleSummary findById(long id);

    @Select("SELECT COUNT(*) FROM sys_role WHERE role_name = #{name}")
    int countByName(String name);

    @Select("SELECT COUNT(*) FROM sys_role WHERE role_code = #{code}")
    int countByCode(String code);

    @Select("SELECT COUNT(*) FROM sys_role WHERE id != #{id} AND role_name = #{name}")
    int countOtherByName(@Param("id") long id, @Param("name") String name);

    @Select("SELECT COUNT(*) FROM sys_role WHERE id != #{id} AND role_code = #{code}")
    int countOtherByCode(@Param("id") long id, @Param("code") String code);

    @Select("SELECT COUNT(*) FROM sys_user_role WHERE role_id = #{id}")
    int countMembers(long id);

    @Select("SELECT id FROM sys_role WHERE role_code = 'ADMIN'")
    Long findAdminRoleId();

    @Insert("INSERT INTO sys_role (role_name, role_code, description) VALUES (#{name}, #{code}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(RoleRow role);

    @Update("UPDATE sys_role SET role_name = #{name}, role_code = #{code}, description = #{description} WHERE id = #{id}")
    void update(RoleRow role);

    @Update("UPDATE sys_user SET role_name = #{newName} WHERE role_name = #{oldName}")
    void updateUserRoleNames(@Param("oldName") String oldName, @Param("newName") String newName);

    @Update("UPDATE sys_role SET enabled = NOT enabled WHERE id = #{id}")
    void toggleStatus(long id);

    @Delete("DELETE FROM sys_role WHERE id = #{id}")
    void delete(long id);

    @Select("SELECT permission_id FROM sys_role_permission WHERE role_id = #{roleId} ORDER BY permission_id")
    List<Long> findPermissionIds(long roleId);

    @Delete("DELETE FROM sys_role_permission WHERE role_id = #{roleId}")
    void deletePermissions(long roleId);

    @Insert("INSERT INTO sys_role_permission (role_id, permission_id) VALUES (#{roleId}, #{permissionId})")
    void addPermission(@Param("roleId") long roleId, @Param("permissionId") long permissionId);

    class RoleRow {
        private long id;
        private String name;
        private String code;
        private String description;

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }
}

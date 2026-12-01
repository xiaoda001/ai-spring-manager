package com.aispringmanager.permission;

import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface PermissionMapper {

    @Select("""
            SELECT p.id, p.permission_name AS name, p.permission_type AS type,
                   p.permission_code AS code, p.route_path AS route,
                   COALESCE(GROUP_CONCAT(r.role_name ORDER BY r.id SEPARATOR '、'), '未授权') AS roles,
                   p.enabled,
                   p.is_builtin AS builtIn
            FROM sys_permission p
            LEFT JOIN sys_role_permission rp ON rp.permission_id = p.id
            LEFT JOIN sys_role r ON r.id = rp.role_id
            GROUP BY p.id ORDER BY p.id
            """)
    List<PermissionResponse> findAll();

    @Select("SELECT id, permission_name AS name, permission_code AS code, enabled FROM sys_permission ORDER BY id")
    List<PermissionOption> findAllOptions();

    @Select("SELECT id, permission_name AS name, permission_type AS type, permission_code AS code, route_path AS route, '' AS roles, enabled, is_builtin AS builtIn FROM sys_permission WHERE id = #{id}")
    PermissionResponse findById(long id);

    @Select("SELECT COUNT(*) FROM sys_permission WHERE permission_code = #{code}")
    int countByCode(String code);

    @Select("SELECT COUNT(*) FROM sys_permission WHERE id != #{id} AND permission_code = #{code}")
    int countOtherByCode(@Param("id") long id, @Param("code") String code);

    @Select("SELECT id FROM sys_permission WHERE enabled = TRUE ORDER BY id")
    List<Long> findEnabledIds();

    @Select("SELECT id FROM sys_permission ORDER BY id")
    List<Long> findAllIds();

    @Select({
            "<script>",
            "SELECT id FROM sys_permission WHERE id IN",
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach>",
            "</script>"
    })
    List<Long> findExistingIds(@Param("ids") List<Long> ids);

    @Insert("INSERT INTO sys_permission (permission_name, permission_type, permission_code, route_path) VALUES (#{name}, #{type}, #{code}, #{route})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(PermissionRow permission);

    @Update("UPDATE sys_permission SET permission_name = #{name}, permission_type = #{type}, permission_code = #{code}, route_path = #{route} WHERE id = #{id}")
    void update(PermissionRow permission);

    @Update("UPDATE sys_permission SET enabled = NOT enabled WHERE id = #{id}")
    void toggleStatus(long id);

    @Delete("DELETE FROM sys_permission WHERE id = #{id}")
    void delete(long id);

    record PermissionOption(long id, String name, String code, boolean enabled) {
    }

    class PermissionRow {
        private long id;
        private String name;
        private String type;
        private String code;
        private String route;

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

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getRoute() {
            return route;
        }

        public void setRoute(String route) {
            this.route = route;
        }
    }
}

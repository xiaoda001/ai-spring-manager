package com.aispringmanager.user;

import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {

    // Mapper 将 Java 方法映射为 SQL；#{...} 使用预编译参数绑定，避免拼接用户输入。
    @Select("SELECT id, display_name, username, email, role_name, enabled, created_at FROM sys_user ORDER BY id")
    List<UserRecord> findAll();

    @Select("SELECT id, display_name, username, email, role_name, enabled, created_at FROM sys_user WHERE id = #{id}")
    UserRecord findById(long id);

    @Select("SELECT COUNT(*) FROM sys_user WHERE username = #{username}")
    int countByUsername(String username);

    @Insert("""
            INSERT INTO sys_user (display_name, username, email, role_name, enabled)
            VALUES (#{displayName}, #{username}, #{email}, #{roleName}, TRUE)
            """)
    // 插入成功后，MyBatis 会把数据库生成的自增 id 写回 UserRecord.id。
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserRecord user);

    @Update("""
            UPDATE sys_user
            SET display_name = #{displayName}, username = #{username}, email = #{email}, role_name = #{roleName}
            WHERE id = #{id}
            """)
    int update(UserRecord user);

    @Update("UPDATE sys_user SET enabled = #{enabled} WHERE id = #{id}")
    int updateStatus(long id, boolean enabled);

    @Update("UPDATE sys_user SET role_name = #{roleName} WHERE id = #{id}")
    int updatePrimaryRoleName(@Param("id") long id, @Param("roleName") String roleName);

    @Delete("DELETE FROM sys_user WHERE id = #{id}")
    int deleteById(long id);
}

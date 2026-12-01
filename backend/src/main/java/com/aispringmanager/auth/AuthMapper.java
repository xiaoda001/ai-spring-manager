package com.aispringmanager.auth;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AuthMapper {

    // 登录查询只返回认证所需字段；密码摘要不会流入普通用户查询或前端响应。
    @Select("""
            SELECT u.id, u.username AS account, u.display_name AS name,
                   u.enabled, c.password_hash AS passwordHash
            FROM sys_user u
            JOIN sys_user_credential c ON c.user_id = u.id
            WHERE u.username = #{account}
            """)
    AuthRecord findForLogin(@Param("account") String account);

    @Select("""
            SELECT u.id, u.username AS account, u.display_name AS name,
                   u.enabled, c.password_hash AS passwordHash
            FROM sys_user u
            JOIN sys_user_credential c ON c.user_id = u.id
            WHERE u.id = #{userId}
            """)
    AuthRecord findForLoginById(@Param("userId") long userId);

    @Select("SELECT id FROM sys_user WHERE username = #{account}")
    Long findUserIdByAccount(@Param("account") String account);

    @Select("SELECT COUNT(*) FROM sys_user_credential WHERE user_id = #{userId}")
    int countCredential(@Param("userId") long userId);

    @Insert("INSERT INTO sys_user_credential (user_id, password_hash) VALUES (#{userId}, #{passwordHash})")
    int insertCredential(@Param("userId") long userId, @Param("passwordHash") String passwordHash);
}

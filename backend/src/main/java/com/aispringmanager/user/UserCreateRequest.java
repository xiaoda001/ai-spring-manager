package com.aispringmanager.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

// 新建用户时要求设置初始密码；密码只接收用于哈希，不会作为用户资料返回。
public record UserCreateRequest(
        @NotBlank @Size(max = 80) String name,
        @NotBlank @Size(max = 80) String account,
        @NotBlank @Email @Size(max = 190) String email,
        @NotEmpty List<@NotNull Long> roleIds,
        @NotBlank @Size(min = 8, max = 72, message = "初始密码长度需为 8 到 72 个字符") String password
) {
}

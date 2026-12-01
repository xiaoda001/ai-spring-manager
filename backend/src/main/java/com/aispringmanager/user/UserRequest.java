package com.aispringmanager.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

// 前端提交的数据形状；Controller 上的 @Valid 会触发这里的字段校验。
public record UserRequest(
        @NotBlank @Size(max = 80) String name,
        @NotBlank @Size(max = 80) String account,
        @NotBlank @Email @Size(max = 190) String email,
        @NotEmpty List<@NotNull Long> roleIds
) {
}

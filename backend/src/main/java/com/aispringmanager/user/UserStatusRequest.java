package com.aispringmanager.user;

import jakarta.validation.constraints.NotNull;

// 包装类型 Boolean 可以区分“未提交”和明确提交 false（停用）。
public record UserStatusRequest(@NotNull Boolean enabled) {
}

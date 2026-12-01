package com.aispringmanager.audit;

public record AuditLogRecord(
        long id,
        String operatorName,
        String operatorAccount,
        String actionName,
        String targetName,
        String detail,
        String ipAddress,
        String createdAt,
        String resultName
) {
}

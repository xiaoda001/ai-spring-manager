package com.aispringmanager.audit;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuditLogService {

    private final AuditLogMapper auditLogMapper;

    public AuditLogService(AuditLogMapper auditLogMapper) {
        this.auditLogMapper = auditLogMapper;
    }

    public void record(String action, String target, String detail) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String account = "system";
        String name = "系统";
        if (authentication instanceof JwtAuthenticationToken jwtAuthentication) {
            account = jwtAuthentication.getToken().getClaimAsString("account");
            name = jwtAuthentication.getToken().getClaimAsString("name");
        }
        String ipAddress = "—";
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            ipAddress = attributes.getRequest().getRemoteAddr();
        }
        auditLogMapper.insert(name == null ? "未知用户" : name,
                account == null ? "unknown" : account, action, target, detail, ipAddress);
    }

    /** 登录发生在 JWT 建立前，操作人信息由认证流程明确传入。 */
    public void recordLogin(String name, String account) {
        String ipAddress = "—";
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            ipAddress = attributes.getRequest().getRemoteAddr();
        }
        auditLogMapper.insert(name, account, "用户登录", name, "账号 " + account + " 登录", ipAddress);
    }

    public PageResponse<AuditLogRecord> findPage(String keyword, String result, String startDate,
            String endDate, int page, int size) {
        String safeKeyword = keyword == null ? "" : keyword.trim();
        String safeResult = result == null || "全部结果".equals(result) ? "" : result;
        String safeStartDate = startDate == null ? "" : startDate;
        String safeEndDate = endDate == null ? "" : endDate;
        long offset = (long) (page - 1) * size;
        return new PageResponse<>(auditLogMapper.findPage(safeKeyword, safeResult, safeStartDate,
                safeEndDate, size, offset), auditLogMapper.count(safeKeyword, safeResult,
                safeStartDate, safeEndDate));
    }
}

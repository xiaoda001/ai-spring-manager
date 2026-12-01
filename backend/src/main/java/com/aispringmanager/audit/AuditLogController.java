package com.aispringmanager.audit;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    @PreAuthorize("@permissionAuthorization.has(authentication, 'logs:view')")
    public PageResponse<AuditLogRecord> findPage(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "") String result,
            @RequestParam(defaultValue = "") String startDate,
            @RequestParam(defaultValue = "") String endDate,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return auditLogService.findPage(keyword, result, startDate, endDate,
                Math.max(page, 1), Math.min(Math.max(size, 1), 100));
    }
}

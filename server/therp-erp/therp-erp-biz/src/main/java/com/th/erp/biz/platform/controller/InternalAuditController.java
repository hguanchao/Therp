package com.th.erp.biz.platform.controller;

import com.th.erp.api.platform.dto.AuditEventDTO;
import com.th.erp.biz.platform.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 服务间审计写入，不通过网关对外暴露。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/audit")
public class InternalAuditController {

    private final AuditLogService auditLogService;

    @PostMapping("/record")
    public void record(@RequestBody AuditEventDTO event) {
        auditLogService.recordInternal(event);
    }
}

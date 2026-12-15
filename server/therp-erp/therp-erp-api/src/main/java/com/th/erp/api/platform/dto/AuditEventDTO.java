package com.th.erp.api.platform.dto;

import lombok.Data;

/**
 * 跨服务审计事件。
 */
@Data
public class AuditEventDTO {

    private String tenantId;
    private Long userId;
    private Integer bizType;
    private Long bizId;
    private Integer action;
    private String detail;
}

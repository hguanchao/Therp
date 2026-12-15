package com.th.erp.api.platform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 跨服务审计事件。
 */
@Data
public class AuditEventDTO {

    @Schema(description = "租户编码")
    private String tenantId;

    @Schema(description = "用户id")
    private Long userId;

    @Schema(description = "业务类型")
    private Integer bizType;

    @Schema(description = "业务单据id")
    private Long bizId;

    @Schema(description = "审计动作")
    private Integer action;

    @Schema(description = "事件详情")
    private String detail;
}

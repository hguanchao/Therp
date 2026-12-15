package com.th.erp.api.settlement.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 日结差异审批参数
 */
@Data
@Schema(description = "SettlementDiffApprove")
public class SettlementDiffApproveDTO {

    @NotNull(message = "审批结果不能为空")
    @Schema(description = "approved")
    private Boolean approved;

    @Schema(description = "备注")
    private String remark;
}

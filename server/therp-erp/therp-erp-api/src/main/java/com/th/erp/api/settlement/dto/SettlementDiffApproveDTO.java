package com.th.erp.api.settlement.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 日结差异审批参数
 */
@Data
public class SettlementDiffApproveDTO {

    @NotNull(message = "审批结果不能为空")
    private Boolean approved;

    private String remark;
}

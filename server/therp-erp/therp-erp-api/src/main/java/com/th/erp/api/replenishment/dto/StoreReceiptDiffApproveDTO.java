package com.th.erp.api.replenishment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 门店收货差异审批参数。
 */
@Data
@Schema(description = "门店收货差异审批")
public class StoreReceiptDiffApproveDTO {

    @NotNull(message = "审批结果不能为空")
    @Schema(description = "是否通过")
    private Boolean approved;

    @Schema(description = "审批意见")
    private String remark;
}

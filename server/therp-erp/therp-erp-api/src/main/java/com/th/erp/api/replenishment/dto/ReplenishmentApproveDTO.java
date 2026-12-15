package com.th.erp.api.replenishment.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 补货审批参数
 */
@Data
@Schema(description = "ReplenishmentApprove")
public class ReplenishmentApproveDTO {

    @Schema(description = "approve备注")
    private String approveRemark;

    @Schema(description = "明细列表")
    private List<Line> lines;

    @Data
    @Schema(description = "明细")
    public static class Line {

        @NotNull(message = "补货明细id不能为空")
        @Schema(description = "行id")
        private Long lineId;

        @NotNull(message = "审批数量不能为空")
        @DecimalMin(value = "0", inclusive = false, message = "审批数量必须大于0")
        @Schema(description = "approved数量")
        private BigDecimal approvedQty;
    }
}

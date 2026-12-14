package com.th.erp.api.replenishment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 补货审批参数
 */
@Data
public class ReplenishmentApproveDTO {

    private String approveRemark;

    private List<Line> lines;

    @Data
    public static class Line {

        @NotNull(message = "补货明细id不能为空")
        private Long lineId;

        @NotNull(message = "审批数量不能为空")
        @DecimalMin(value = "0", inclusive = false, message = "审批数量必须大于0")
        private BigDecimal approvedQty;
    }
}

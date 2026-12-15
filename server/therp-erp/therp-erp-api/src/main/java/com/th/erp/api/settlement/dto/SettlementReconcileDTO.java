package com.th.erp.api.settlement.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 日结对账参数
 */
@Data
@Schema(description = "SettlementReconcile")
public class SettlementReconcileDTO {

    @NotNull(message = "实际现金不能为空")
    @DecimalMin(value = "0", message = "实际现金不能小于0")
    @Schema(description = "actualCash")
    private BigDecimal actualCash;

    @Valid
    @Schema(description = "支付列表")
    private List<Payment> payments;

    @Schema(description = "difference原因")
    private String differenceReason;

    @Data
    @Schema(description = "支付")
    public static class Payment {

        @NotNull(message = "支付方式不能为空")
        @Schema(description = "method")
        private Integer method;

        @NotNull(message = "实际金额不能为空")
        @DecimalMin(value = "0", message = "实际金额不能小于0")
        @Schema(description = "actual金额")
        private BigDecimal actualAmount;

        @Schema(description = "备注")
        private String remark;
    }
}

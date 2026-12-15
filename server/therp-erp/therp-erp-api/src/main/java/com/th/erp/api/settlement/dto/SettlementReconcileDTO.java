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
@Schema(description = "门店日结单")
public class SettlementReconcileDTO {

    @NotNull(message = "实际现金不能为空")
    @DecimalMin(value = "0", message = "实际现金不能小于0")
    @Schema(description = "实收现金")
    private BigDecimal actualCash;

    @Valid
    @Schema(description = "支付列表")
    private List<Payment> payments;

    @Schema(description = "difference原因")
    private String differenceReason;

    @Data
    @Schema(description = "日结各支付方式对账结果")
    public static class Payment {

        @NotNull(message = "支付方式不能为空")
        @Schema(description = "支付方式")
        private Integer method;

        @NotNull(message = "实际金额不能为空")
        @DecimalMin(value = "0", message = "实际金额不能小于0")
        @Schema(description = "实际金额")
        private BigDecimal actualAmount;

        @Schema(description = "备注")
        private String remark;
    }
}

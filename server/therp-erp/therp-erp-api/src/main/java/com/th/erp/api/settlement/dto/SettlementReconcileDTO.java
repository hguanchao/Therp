package com.th.erp.api.settlement.dto;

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
public class SettlementReconcileDTO {

    @NotNull(message = "实际现金不能为空")
    @DecimalMin(value = "0", message = "实际现金不能小于0")
    private BigDecimal actualCash;

    @Valid
    private List<Payment> payments;

    private String differenceReason;

    @Data
    public static class Payment {

        @NotNull(message = "支付方式不能为空")
        private Integer method;

        @NotNull(message = "实际金额不能为空")
        @DecimalMin(value = "0", message = "实际金额不能小于0")
        private BigDecimal actualAmount;

        private String remark;
    }
}

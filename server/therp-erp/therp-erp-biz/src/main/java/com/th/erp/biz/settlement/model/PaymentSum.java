package com.th.erp.biz.settlement.model;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 支付方式汇总
 */
@Data
@Schema(description = "支付合计")
public class PaymentSum {

    @Schema(description = "method")
    private Integer method;
    @Schema(description = "金额")
    private BigDecimal amount;
}

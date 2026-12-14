package com.th.erp.biz.settlement.model;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 支付方式汇总
 */
@Data
public class PaymentSum {

    private Integer method;
    private BigDecimal amount;
}

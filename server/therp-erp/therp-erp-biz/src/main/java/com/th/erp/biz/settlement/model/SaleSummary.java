package com.th.erp.biz.settlement.model;

import lombok.Data;

import java.math.BigDecimal;

/**
 * POS 销售汇总
 */
@Data
public class SaleSummary {

    private BigDecimal grossSales;
    private BigDecimal returnAmount;
    private BigDecimal netSales;
    private BigDecimal taxAmount;
    private BigDecimal costAmount;
}

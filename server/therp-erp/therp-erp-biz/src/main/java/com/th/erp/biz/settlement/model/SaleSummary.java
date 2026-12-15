package com.th.erp.biz.settlement.model;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import java.math.BigDecimal;

/**
 * POS 销售汇总
 */
@Data
@Schema(description = "销售Summary")
public class SaleSummary {

    @Schema(description = "含税销售额")
    private BigDecimal grossSales;
    @Schema(description = "return金额")
    private BigDecimal returnAmount;
    @Schema(description = "净销售额")
    private BigDecimal netSales;
    @Schema(description = "税额")
    private BigDecimal taxAmount;
    @Schema(description = "成本金额")
    private BigDecimal costAmount;
}

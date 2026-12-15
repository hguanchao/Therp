package com.th.erp.api.reporting.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 门店毛利报表
 */
@Data
@Schema(description = "门店毛利报表")
public class StoreProfitReportVO {

    @Schema(description = "门店id")
    private Long storeId;

    @ExcelProperty("门店")
    @Schema(description = "门店名称")
    private String storeName;

    @ExcelProperty("销售收入")
    @Schema(description = "revenue")
    private BigDecimal revenue;

    @ExcelProperty("销售成本")
    @Schema(description = "成本金额")
    private BigDecimal costAmount;

    @ExcelProperty("毛利")
    @Schema(description = "毛利")
    private BigDecimal grossProfit;

    @ExcelProperty("毛利率")
    @Schema(description = "grossMargin")
    private BigDecimal grossMargin;
}

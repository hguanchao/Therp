package com.th.erp.api.reporting.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 门店毛利报表
 */
@Data
public class StoreProfitReportVO {

    private Long storeId;

    @ExcelProperty("门店")
    private String storeName;

    @ExcelProperty("销售收入")
    private BigDecimal revenue;

    @ExcelProperty("销售成本")
    private BigDecimal costAmount;

    @ExcelProperty("毛利")
    private BigDecimal grossProfit;

    @ExcelProperty("毛利率")
    private BigDecimal grossMargin;
}

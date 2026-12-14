package com.th.erp.api.reporting.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品销售报表
 */
@Data
public class ProductSalesReportVO {

    private Long productId;

    @ExcelProperty("商品编码")
    private String productCode;

    @ExcelProperty("商品名称")
    private String productName;

    @ExcelProperty("单位")
    private String unit;

    @ExcelProperty("销售数量")
    private BigDecimal qty;

    @ExcelProperty("含税销售额")
    private BigDecimal grossSales;

    @ExcelProperty("不含税销售额")
    private BigDecimal netSales;

    @ExcelProperty("税额")
    private BigDecimal taxAmount;

    @ExcelProperty("成本")
    private BigDecimal costAmount;

    @ExcelProperty("毛利")
    private BigDecimal grossProfit;

    @ExcelProperty("毛利率")
    private BigDecimal grossMargin;
}

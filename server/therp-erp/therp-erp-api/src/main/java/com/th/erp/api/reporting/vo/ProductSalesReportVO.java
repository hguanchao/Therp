package com.th.erp.api.reporting.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品销售报表
 */
@Data
@Schema(description = "商品销售报表")
public class ProductSalesReportVO {

    @Schema(description = "商品id")
    private Long productId;

    @ExcelProperty("商品编码")
    @Schema(description = "商品编码")
    private String productCode;

    @ExcelProperty("商品名称")
    @Schema(description = "商品名称")
    private String productName;

    @ExcelProperty("品类")
    @Schema(description = "商品品类")
    private String category;

    @ExcelProperty("单位")
    @Schema(description = "unit")
    private String unit;

    @ExcelProperty("销售数量")
    @Schema(description = "数量")
    private BigDecimal qty;

    @ExcelProperty("含税销售额")
    @Schema(description = "含税销售额")
    private BigDecimal grossSales;

    @ExcelProperty("不含税销售额")
    @Schema(description = "净销售额")
    private BigDecimal netSales;

    @ExcelProperty("税额")
    @Schema(description = "税额")
    private BigDecimal taxAmount;

    @ExcelProperty("成本")
    @Schema(description = "成本金额")
    private BigDecimal costAmount;

    @ExcelProperty("毛利")
    @Schema(description = "毛利")
    private BigDecimal grossProfit;

    @ExcelProperty("毛利率")
    @Schema(description = "grossMargin")
    private BigDecimal grossMargin;
}

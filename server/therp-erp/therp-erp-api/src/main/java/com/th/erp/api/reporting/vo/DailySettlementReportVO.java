package com.th.erp.api.reporting.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 日结汇总报表
 */
@Data
@Schema(description = "日结报表")
public class DailySettlementReportVO {

    @Schema(description = "门店id")
    private Long storeId;

    @ExcelProperty("门店")
    @Schema(description = "门店名称")
    private String storeName;

    @ExcelProperty("业务日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "业务日期")
    private Date bizDate;

    @Schema(description = "状态")
    private Integer status;

    @ExcelProperty("含税销售")
    @Schema(description = "含税销售额")
    private BigDecimal grossSales;

    @ExcelProperty("退货金额")
    @Schema(description = "return金额")
    private BigDecimal returnAmount;

    @ExcelProperty("净销售")
    @Schema(description = "净销售额")
    private BigDecimal netSales;

    @ExcelProperty("系统现金")
    @Schema(description = "expectedCash")
    private BigDecimal expectedCash;

    @ExcelProperty("实际现金")
    @Schema(description = "actualCash")
    private BigDecimal actualCash;

    @ExcelProperty("现金差异")
    @Schema(description = "cashDiff")
    private BigDecimal cashDiff;

    @ExcelProperty("总差异")
    @Schema(description = "总数Diff")
    private BigDecimal totalDiff;

    @ExcelProperty("凭证号")
    @Schema(description = "voucher编号")
    private String voucherNo;
}

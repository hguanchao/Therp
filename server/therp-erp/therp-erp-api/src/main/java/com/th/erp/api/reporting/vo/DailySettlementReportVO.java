package com.th.erp.api.reporting.vo;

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
public class DailySettlementReportVO {

    private Long storeId;

    @ExcelProperty("门店")
    private String storeName;

    @ExcelProperty("业务日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date bizDate;

    private Integer status;

    @ExcelProperty("含税销售")
    private BigDecimal grossSales;

    @ExcelProperty("退货金额")
    private BigDecimal returnAmount;

    @ExcelProperty("净销售")
    private BigDecimal netSales;

    @ExcelProperty("系统现金")
    private BigDecimal expectedCash;

    @ExcelProperty("实际现金")
    private BigDecimal actualCash;

    @ExcelProperty("现金差异")
    private BigDecimal cashDiff;

    @ExcelProperty("总差异")
    private BigDecimal totalDiff;

    @ExcelProperty("凭证号")
    private String voucherNo;
}

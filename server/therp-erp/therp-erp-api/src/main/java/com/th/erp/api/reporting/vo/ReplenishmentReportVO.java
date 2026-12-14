package com.th.erp.api.reporting.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 补货执行报表
 */
@Data
public class ReplenishmentReportVO {

    private Long requestId;

    @ExcelProperty("补货单号")
    private String requestNo;

    private Long storeId;

    @ExcelProperty("门店")
    private String storeName;

    @ExcelProperty("申请日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date requestDate;

    private Integer status;

    @ExcelProperty("申请量")
    private BigDecimal requestedQty;

    @ExcelProperty("审批量")
    private BigDecimal approvedQty;

    @ExcelProperty("发货量")
    private BigDecimal shippedQty;

    @ExcelProperty("收货量")
    private BigDecimal receivedQty;

    @ExcelProperty("差异量")
    private BigDecimal diffQty;

    @ExcelProperty("执行率")
    private BigDecimal executionRate;
}

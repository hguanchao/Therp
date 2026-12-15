package com.th.erp.api.reporting.vo;

import io.swagger.v3.oas.annotations.media.Schema;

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
@Schema(description = "补货报表")
public class ReplenishmentReportVO {

    @Schema(description = "补货申请id")
    private Long requestId;

    @ExcelProperty("补货单号")
    @Schema(description = "补货申请单号")
    private String requestNo;

    @Schema(description = "门店id")
    private Long storeId;

    @ExcelProperty("门店")
    @Schema(description = "门店名称")
    private String storeName;

    @ExcelProperty("申请日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "申请日期")
    private Date requestDate;

    @Schema(description = "补货状态")
    private Integer status;

    @ExcelProperty("申请量")
    @Schema(description = "申请数量")
    private BigDecimal requestedQty;

    @ExcelProperty("审批量")
    @Schema(description = "审批数量")
    private BigDecimal approvedQty;

    @ExcelProperty("发货量")
    @Schema(description = "发货数量")
    private BigDecimal shippedQty;

    @ExcelProperty("收货量")
    @Schema(description = "收货数量")
    private BigDecimal receivedQty;

    @ExcelProperty("差异量")
    @Schema(description = "差异数量")
    private BigDecimal diffQty;

    @ExcelProperty("执行率")
    @Schema(description = "执行率")
    private BigDecimal executionRate;
}

package com.th.erp.api.reporting.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 门店销售日报
 */
@Data
@Schema(description = "门店销售报表")
public class StoreSalesReportVO {

    @Schema(description = "门店id")
    private Long storeId;

    @ExcelProperty("门店")
    @Schema(description = "门店名称")
    private String storeName;

    @ExcelProperty("业务日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "业务日期")
    private Date bizDate;

    @ExcelProperty("含税销售")
    @Schema(description = "含税销售额")
    private BigDecimal grossSales;

    @ExcelProperty("退货金额")
    @Schema(description = "return金额")
    private BigDecimal returnAmount;

    @ExcelProperty("净销售")
    @Schema(description = "净销售额")
    private BigDecimal netSales;

    @ExcelProperty("税额")
    @Schema(description = "税额")
    private BigDecimal taxAmount;

    @ExcelProperty("成本")
    @Schema(description = "成本金额")
    private BigDecimal costAmount;

    @ExcelProperty("销售笔数")
    @Schema(description = "order数量")
    private Long orderCount;

    @ExcelProperty("客单价")
    @Schema(description = "average订单金额")
    private BigDecimal averageOrderAmount;

    @ExcelProperty("现金")
    @Schema(description = "cash金额")
    private BigDecimal cashAmount;

    @ExcelProperty("微信")
    @Schema(description = "wechat金额")
    private BigDecimal wechatAmount;

    @ExcelProperty("支付宝")
    @Schema(description = "alipay金额")
    private BigDecimal alipayAmount;
}

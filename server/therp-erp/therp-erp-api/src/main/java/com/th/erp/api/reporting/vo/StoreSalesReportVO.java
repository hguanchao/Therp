package com.th.erp.api.reporting.vo;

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
public class StoreSalesReportVO {

    private Long storeId;

    @ExcelProperty("门店")
    private String storeName;

    @ExcelProperty("业务日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date bizDate;

    @ExcelProperty("含税销售")
    private BigDecimal grossSales;

    @ExcelProperty("退货金额")
    private BigDecimal returnAmount;

    @ExcelProperty("净销售")
    private BigDecimal netSales;

    @ExcelProperty("税额")
    private BigDecimal taxAmount;

    @ExcelProperty("成本")
    private BigDecimal costAmount;

    @ExcelProperty("销售笔数")
    private Long orderCount;

    @ExcelProperty("客单价")
    private BigDecimal averageOrderAmount;

    @ExcelProperty("现金")
    private BigDecimal cashAmount;

    @ExcelProperty("微信")
    private BigDecimal wechatAmount;

    @ExcelProperty("支付宝")
    private BigDecimal alipayAmount;
}

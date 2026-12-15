package com.th.erp.api.retail.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * POS 销售单展示对象
 */
@Data
@Schema(description = "POS 销售单展示对象")
public class PosSaleVO {

    @Schema(description = "id")
    private Long id;
    @Schema(description = "公司id")
    private Long companyId;
    @Schema(description = "门店id")
    private Long storeId;
    @Schema(description = "班次id")
    private Long shiftId;
    @Schema(description = "销售单号")
    private String saleNo;
    @Schema(description = "客户端销售单id")
    private String clientSaleId;
    @Schema(description = "销售类型")
    private Integer saleType;
    @Schema(description = "原销售单id")
    private Long originalSaleId;
    @Schema(description = "原销售单号")
    private String originalSaleNo;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "业务日期")
    private Date bizDate;

    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "含税金额")
    private BigDecimal grossAmount;
    @Schema(description = "优惠金额")
    private BigDecimal discountAmount;
    @Schema(description = "净额")
    private BigDecimal netAmount;
    @Schema(description = "税额")
    private BigDecimal taxAmount;
    @Schema(description = "成本金额")
    private BigDecimal costAmount;
    @Schema(description = "离线标记")
    private Integer offlineFlag;
    @Schema(description = "同步状态")
    private Integer syncStatus;
    @Schema(description = "日结id")
    private Long dailyId;
    @Schema(description = "收银员id")
    private Long cashierId;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "明细列表")
    private List<Line> lines;
    @Schema(description = "支付列表")
    private List<Payment> payments;

    @Data
    @Schema(description = "明细")
    public static class Line {
        @Schema(description = "id")
        private Long id;
        @Schema(description = "行号")
        private Integer lineNo;
        @Schema(description = "商品id")
        private Long productId;
        @Schema(description = "商品编码")
        private String productCode;
        @Schema(description = "商品名称")
        private String productName;
        @Schema(description = "批次id")
        private Long batchId;
        @Schema(description = "数量")
        private BigDecimal qty;
        @Schema(description = "零售价")
        private BigDecimal retailPrice;
        @Schema(description = "净额")
        private BigDecimal netAmount;
        @Schema(description = "税率")
        private BigDecimal taxRate;
        @Schema(description = "税额")
        private BigDecimal taxAmount;
        @Schema(description = "单位成本")
        private BigDecimal costUnit;
        @Schema(description = "成本金额")
        private BigDecimal costAmount;
    }

    @Data
    @Schema(description = "支付")
    public static class Payment {
        @Schema(description = "id")
        private Long id;
        @Schema(description = "支付方式")
        private Integer paymentMethod;
        @Schema(description = "金额")
        private BigDecimal amount;
        @Schema(description = "交易流水号")
        private String transactionNo;
        @Schema(description = "状态")
        private Integer status;
    }
}

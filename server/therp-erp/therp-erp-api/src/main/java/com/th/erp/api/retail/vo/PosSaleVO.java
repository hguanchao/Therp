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
@Schema(description = "POS 销售单和退货单")
public class PosSaleVO {

    @Schema(description = "主键id")
    private Long id;
    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "门店id")
    private Long storeId;
    @Schema(description = "POS班次id")
    private Long shiftId;
    @Schema(description = "销售或退货单号")
    private String saleNo;
    @Schema(description = "客户端生成的销售唯一标识")
    private String clientSaleId;
    @Schema(description = "单据类型 1=销售 2=退货")
    private Integer saleType;
    @Schema(description = "退货对应的原销售单id")
    private Long originalSaleId;
    @Schema(description = "原销售单号")
    private String originalSaleNo;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "业务日期")
    private Date bizDate;

    @Schema(description = "单据状态 1=完成 2=部分退货 3=已全部退货 4=已取消")
    private Integer status;
    @Schema(description = "含税金额")
    private BigDecimal grossAmount;
    @Schema(description = "折扣金额")
    private BigDecimal discountAmount;
    @Schema(description = "不含税净额")
    private BigDecimal netAmount;
    @Schema(description = "税额")
    private BigDecimal taxAmount;
    @Schema(description = "成本金额")
    private BigDecimal costAmount;
    @Schema(description = "离线销售标记 0=在线 1=离线")
    private Integer offlineFlag;
    @Schema(description = "离线同步状态 1=待同步 2=已同步 3=库存冲突")
    private Integer syncStatus;
    @Schema(description = "日结单id")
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
    @Schema(description = "POS 销售商品明细")
    public static class Line {
        @Schema(description = "主键id")
        private Long id;
        @Schema(description = "单据行号")
        private Integer lineNo;
        @Schema(description = "商品id")
        private Long productId;
        @Schema(description = "商品编码")
        private String productCode;
        @Schema(description = "商品名称")
        private String productName;
        @Schema(description = "库存批次id")
        private Long batchId;
        @Schema(description = "数量")
        private BigDecimal qty;
        @Schema(description = "门店零售价")
        private BigDecimal retailPrice;
        @Schema(description = "不含税净额")
        private BigDecimal netAmount;
        @Schema(description = "税率百分比")
        private BigDecimal taxRate;
        @Schema(description = "税额")
        private BigDecimal taxAmount;
        @Schema(description = "单位成本")
        private BigDecimal costUnit;
        @Schema(description = "成本金额")
        private BigDecimal costAmount;
    }

    @Data
    @Schema(description = "POS 支付和退款明细")
    public static class Payment {
        @Schema(description = "主键id")
        private Long id;
        @Schema(description = "支付方式 1=现金 2=微信 3=支付宝")
        private Integer paymentMethod;
        @Schema(description = "支付金额")
        private BigDecimal amount;
        @Schema(description = "支付或退款交易流水号")
        private String transactionNo;
        @Schema(description = "支付记录状态 1=有效")
        private Integer status;
    }
}

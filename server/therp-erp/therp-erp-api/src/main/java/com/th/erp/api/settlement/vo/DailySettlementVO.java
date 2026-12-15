package com.th.erp.api.settlement.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 日结展示对象
 */
@Data
@Schema(description = "DailySettlement")
public class DailySettlementVO {

    @Schema(description = "id")
    private Long id;
    @Schema(description = "公司id")
    private Long companyId;
    @Schema(description = "门店id")
    private Long storeId;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "业务日期")
    private Date bizDate;

    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "含税销售额")
    private BigDecimal grossSales;
    @Schema(description = "return金额")
    private BigDecimal returnAmount;
    @Schema(description = "净销售额")
    private BigDecimal netSales;
    @Schema(description = "税额")
    private BigDecimal taxAmount;
    @Schema(description = "成本金额")
    private BigDecimal costAmount;
    @Schema(description = "expectedCash")
    private BigDecimal expectedCash;
    @Schema(description = "actualCash")
    private BigDecimal actualCash;
    @Schema(description = "cashDiff")
    private BigDecimal cashDiff;
    @Schema(description = "总数Diff")
    private BigDecimal totalDiff;
    @Schema(description = "凭证id")
    private Long voucherId;
    @Schema(description = "voucher编号")
    private String voucherNo;
    @Schema(description = "confirmedBy")
    private Long confirmedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "confirmedAt")
    private Date confirmedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "支付列表")
    private List<Payment> payments;
    @Schema(description = "diffs")
    private List<Diff> diffs;

    @Data
    @Schema(description = "支付")
    public static class Payment {
        @Schema(description = "id")
        private Long id;
        @Schema(description = "支付方式")
        private Integer paymentMethod;
        @Schema(description = "expected金额")
        private BigDecimal expectedAmount;
        @Schema(description = "actual金额")
        private BigDecimal actualAmount;
        @Schema(description = "difference")
        private BigDecimal difference;
        @Schema(description = "备注")
        private String remark;
    }

    @Data
    @Schema(description = "Diff")
    public static class Diff {
        @Schema(description = "id")
        private Long id;
        @Schema(description = "支付方式")
        private Integer paymentMethod;
        @Schema(description = "difference")
        private BigDecimal difference;
        @Schema(description = "reason")
        private String reason;
        @Schema(description = "状态")
        private Integer status;
        @Schema(description = "appliedBy")
        private Long appliedBy;
        @Schema(description = "approvedBy")
        private Long approvedBy;
        @Schema(description = "approvedAt")
        private Date approvedAt;
    }
}

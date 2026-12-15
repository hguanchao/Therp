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
@Schema(description = "门店日结单")
public class DailySettlementVO {

    @Schema(description = "主键id")
    private Long id;
    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "门店id")
    private Long storeId;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "业务日期")
    private Date bizDate;

    @Schema(description = "日结状态 1=待对账 2=对账中 3=差异待审批 4=已确认 5=已过账 6=已反结账")
    private Integer status;
    @Schema(description = "含税销售额")
    private BigDecimal grossSales;
    @Schema(description = "退货金额")
    private BigDecimal returnAmount;
    @Schema(description = "净销售额")
    private BigDecimal netSales;
    @Schema(description = "税额")
    private BigDecimal taxAmount;
    @Schema(description = "成本金额")
    private BigDecimal costAmount;
    @Schema(description = "系统应收现金")
    private BigDecimal expectedCash;
    @Schema(description = "实收现金")
    private BigDecimal actualCash;
    @Schema(description = "现金差异金额")
    private BigDecimal cashDiff;
    @Schema(description = "各支付方式实际金额与系统应收金额差异合计")
    private BigDecimal totalDiff;
    @Schema(description = "日结生成的会计凭证id")
    private Long voucherId;
    @Schema(description = "voucher编号")
    private String voucherNo;
    @Schema(description = "确认人ID")
    private Long confirmedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "确认时间")
    private Date confirmedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "支付列表")
    private List<Payment> payments;
    @Schema(description = "差异列表")
    private List<Diff> diffs;

    @Data
    @Schema(description = "日结各支付方式对账结果")
    public static class Payment {
        @Schema(description = "主键id")
        private Long id;
        @Schema(description = "支付方式 1=现金 2=微信 3=支付宝")
        private Integer paymentMethod;
        @Schema(description = "系统应收金额")
        private BigDecimal expectedAmount;
        @Schema(description = "实际金额")
        private BigDecimal actualAmount;
        @Schema(description = "差异金额")
        private BigDecimal difference;
        @Schema(description = "备注")
        private String remark;
    }

    @Data
    @Schema(description = "日结差异及审批记录")
    public static class Diff {
        @Schema(description = "主键id")
        private Long id;
        @Schema(description = "支付方式 1=现金 2=微信 3=支付宝")
        private Integer paymentMethod;
        @Schema(description = "差异金额")
        private BigDecimal difference;
        @Schema(description = "原因或说明")
        private String reason;
        @Schema(description = "差异审批状态 1=待审批 2=已通过 3=已拒绝")
        private Integer status;
        @Schema(description = "申请人ID")
        private Long appliedBy;
        @Schema(description = "审批人ID")
        private Long approvedBy;
        @Schema(description = "审批时间")
        private Date approvedAt;
    }
}

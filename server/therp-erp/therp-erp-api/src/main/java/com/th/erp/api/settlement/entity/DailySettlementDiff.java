package com.th.erp.api.settlement.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 日结差异及审批记录
 */
@Data
@TableName("set_daily_diff")
@EqualsAndHashCode(callSuper = true)
public class DailySettlementDiff extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 日结单id
     */
    private Long dailyId;

    /**
     * 支付方式 1=现金 2=微信 3=支付宝
     */
    private Integer paymentMethod;

    /**
     * 差异金额
     */
    private BigDecimal difference;

    /**
     * 原因或说明
     */
    private String reason;

    /**
     * 差异审批状态 1=待审批 2=已通过 3=已拒绝
     */
    private Integer status;

    /**
     * 申请人ID
     */
    private Long appliedBy;

    /**
     * 审批人ID
     */
    private Long approvedBy;

    /**
     * 审批时间
     */
    private Date approvedAt;
}

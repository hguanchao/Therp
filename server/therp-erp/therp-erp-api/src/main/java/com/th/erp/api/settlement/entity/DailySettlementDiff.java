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
 * 日结差异审批
 */
@Data
@TableName("set_daily_diff")
@EqualsAndHashCode(callSuper = true)
public class DailySettlementDiff extends BaseEntity implements Serializable {

    /**
     * 数据id
     */
    @TableId
    private Long id;

    /**
     * 日结id
     */
    private Long dailyId;

    /**
     * 支付方式
     */
    private Integer paymentMethod;

    /**
     * 差异
     */
    private BigDecimal difference;

    /**
     * 原因
     */
    private String reason;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 执行人
     */
    private Long appliedBy;

    /**
     * 审批人
     */
    private Long approvedBy;

    /**
     * 审批时间
     */
    private Date approvedAt;
}

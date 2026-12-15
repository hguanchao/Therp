package com.th.erp.api.settlement.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 日结各支付方式对账结果
 */
@Data
@TableName("set_daily_payment")
@EqualsAndHashCode(callSuper = true)
public class DailySettlementPayment extends BaseEntity implements Serializable {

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
     * 系统应收金额
     */
    private BigDecimal expectedAmount;

    /**
     * 实际金额
     */
    private BigDecimal actualAmount;

    /**
     * 差异金额
     */
    private BigDecimal difference;

    /**
     * 备注
     */
    private String remark;
}

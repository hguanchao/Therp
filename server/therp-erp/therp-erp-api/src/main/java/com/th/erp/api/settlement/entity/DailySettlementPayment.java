package com.th.erp.api.settlement.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 日结支付汇总
 */
@Data
@TableName("set_daily_payment")
@EqualsAndHashCode(callSuper = true)
public class DailySettlementPayment extends BaseEntity implements Serializable {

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
     * 应收金额
     */
    private BigDecimal expectedAmount;

    /**
     * 实收金额
     */
    private BigDecimal actualAmount;

    /**
     * 差异
     */
    private BigDecimal difference;

    /**
     * 备注
     */
    private String remark;
}

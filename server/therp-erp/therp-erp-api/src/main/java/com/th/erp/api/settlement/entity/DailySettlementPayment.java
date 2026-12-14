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

    @TableId
    private Long id;

    private Long dailyId;

    private Integer paymentMethod;

    private BigDecimal expectedAmount;

    private BigDecimal actualAmount;

    private BigDecimal difference;

    private String remark;
}

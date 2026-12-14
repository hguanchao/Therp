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

    @TableId
    private Long id;

    private Long dailyId;

    private Integer paymentMethod;

    private BigDecimal difference;

    private String reason;

    private Integer status;

    private Long appliedBy;

    private Long approvedBy;

    private Date approvedAt;
}

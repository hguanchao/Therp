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
 * 门店日结
 */
@Data
@TableName("set_daily")
@EqualsAndHashCode(callSuper = true)
public class DailySettlement extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long companyId;

    private Long storeId;

    private Date bizDate;

    private Integer status;

    private BigDecimal grossSales;

    private BigDecimal returnAmount;

    private BigDecimal netSales;

    private BigDecimal taxAmount;

    private BigDecimal costAmount;

    private BigDecimal expectedCash;

    private BigDecimal actualCash;

    private BigDecimal cashDiff;

    private BigDecimal totalDiff;

    private Long voucherId;

    private Long confirmedBy;

    private Date confirmedAt;

    private Integer version;
}

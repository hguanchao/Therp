package com.th.erp.api.retail.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * POS 班次
 */
@Data
@TableName("pos_shift")
@EqualsAndHashCode(callSuper = true)
public class PosShift extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long companyId;

    private Long storeId;

    private String shiftNo;

    private Long userId;

    private Integer status;

    private BigDecimal openingCash;

    private BigDecimal expectedCash;

    private BigDecimal actualCash;

    private BigDecimal cashDiff;

    private Date openedAt;

    private Date closedAt;
}

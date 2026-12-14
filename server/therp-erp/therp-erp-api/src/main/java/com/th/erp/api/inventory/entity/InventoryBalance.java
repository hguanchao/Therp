package com.th.erp.api.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 库存余额
 */
@Data
@TableName("inv_balance")
@EqualsAndHashCode(callSuper = true)
public class InventoryBalance extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long companyId;

    private Long warehouseId;

    private Long productId;

    private Long batchId;

    private Integer stockStatus;

    private BigDecimal qty;

    private BigDecimal lockedQty;

    private BigDecimal unitCost;

    private BigDecimal amount;

    private Integer version;
}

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

    /**
     * 数据id
     */
    @TableId
    private Long id;

    /**
     * 公司id
     */
    private Long companyId;

    /**
     * 仓库id
     */
    private Long warehouseId;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * 批次id
     */
    private Long batchId;

    /**
     * 库存状态
     */
    private Integer stockStatus;

    /**
     * 数量
     */
    private BigDecimal qty;

    /**
     * 锁定数量
     */
    private BigDecimal lockedQty;

    /**
     * 单位成本
     */
    private BigDecimal unitCost;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 版本号
     */
    private Integer version;
}

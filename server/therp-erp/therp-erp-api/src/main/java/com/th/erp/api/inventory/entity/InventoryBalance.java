package com.th.erp.api.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 仓库商品批次库存余额
 */
@Data
@TableName("inv_balance")
@EqualsAndHashCode(callSuper = true)
public class InventoryBalance extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 所属公司id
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
     * 库存批次id
     */
    private Long batchId;

    /**
     * 库存状态 1=可用
     */
    private Integer stockStatus;

    /**
     * 当前账面库存数量
     */
    private BigDecimal qty;

    /**
     * 已被业务锁定但尚未扣减的数量
     */
    private BigDecimal lockedQty;

    /**
     * 移动加权平均单位成本
     */
    private BigDecimal unitCost;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 乐观锁版本号
     */
    private Integer version;
}

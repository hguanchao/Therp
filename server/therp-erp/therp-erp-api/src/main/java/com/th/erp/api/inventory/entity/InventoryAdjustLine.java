package com.th.erp.api.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 库存调整单明细
 */
@Data
@TableName("inv_adjust_line")
@EqualsAndHashCode(callSuper = true)
public class InventoryAdjustLine extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 库存调整单id
     */
    private Long adjustId;

    /**
     * 单据行号
     */
    private Integer lineNo;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * 库存批次id
     */
    private Long batchId;

    /**
     * 调整数量
     */
    private BigDecimal qty;

    /**
     * 单位成本
     */
    private BigDecimal unitCost;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 行调整原因
     */
    private String reason;
}

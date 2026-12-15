package com.th.erp.api.replenishment.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 调拨出库批次成本明细
 */
@Data
@TableName("inv_transfer_line")
@EqualsAndHashCode(callSuper = true)
public class InventoryTransferLine extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 调拨单id
     */
    private Long transferId;

    /**
     * 单据行号
     */
    private Integer lineNo;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * 出库批次id
     */
    private Long batchId;

    /**
     * 数量
     */
    private BigDecimal qty;

    /**
     * 已收货数量
     */
    private BigDecimal receivedQty;

    /**
     * 收货差异核销数量
     */
    private BigDecimal diffQty;

    /**
     * 调拨结转单位成本
     */
    private BigDecimal unitCost;

    /**
     * 金额
     */
    private BigDecimal amount;
}

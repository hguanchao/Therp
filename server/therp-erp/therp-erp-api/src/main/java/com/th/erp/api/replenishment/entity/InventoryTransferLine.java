package com.th.erp.api.replenishment.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 库存调拨明细
 */
@Data
@TableName("inv_transfer_line")
@EqualsAndHashCode(callSuper = true)
public class InventoryTransferLine extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long transferId;

    private Integer lineNo;

    private Long productId;

    private Long batchId;

    private BigDecimal qty;

    private BigDecimal receivedQty;

    private BigDecimal unitCost;

    private BigDecimal amount;
}

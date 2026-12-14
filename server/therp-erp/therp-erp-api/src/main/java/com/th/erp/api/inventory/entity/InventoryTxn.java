package com.th.erp.api.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 库存流水
 */
@Data
@TableName("inv_txn")
@EqualsAndHashCode(callSuper = true)
public class InventoryTxn extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long companyId;

    private String txnNo;

    private Integer txnType;

    private Integer bizType;

    private Long bizId;

    private Long bizLineId;

    private Long warehouseId;

    private Long productId;

    private Long batchId;

    private BigDecimal qty;

    private BigDecimal unitCost;

    private BigDecimal amount;

    private Date occurredAt;
}

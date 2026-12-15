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
     * 库存流水号
     */
    private String txnNo;

    /**
     * 流水类型
     */
    private Integer txnType;

    /**
     * 业务类型
     */
    private Integer bizType;

    /**
     * 业务id
     */
    private Long bizId;

    /**
     * 业务明细id
     */
    private Long bizLineId;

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
     * 数量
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
     * 发生时间
     */
    private Date occurredAt;
}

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
 * 库存增减流水
 */
@Data
@TableName("inv_txn")
@EqualsAndHashCode(callSuper = true)
public class InventoryTxn extends BaseEntity implements Serializable {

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
     * 库存流水号
     */
    private String txnNo;

    /**
     * 库存事务类型 1=入库 2=出库
     */
    private Integer txnType;

    /**
     * 库存业务类型 1=采购入库 2=采购红冲 3=调拨出库 4=调拨入库 5=销售出库 6=退货入库 7=调整入库 8=期初库存
     */
    private Integer bizType;

    /**
     * 业务单据ID
     */
    private Long bizId;

    /**
     * 业务单据行ID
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
     * 库存批次id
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
     * 业务发生时间
     */
    private Date occurredAt;
}

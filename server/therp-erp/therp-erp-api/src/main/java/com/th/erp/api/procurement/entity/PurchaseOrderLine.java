package com.th.erp.api.procurement.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 采购订单商品明细
 */
@Data
@TableName("pur_order_line")
@EqualsAndHashCode(callSuper = true)
public class PurchaseOrderLine extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 采购订单id
     */
    private Long orderId;

    /**
     * 单据行号
     */
    private Integer lineNo;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * 数量
     */
    private BigDecimal qty;

    /**
     * 累计已收货数量
     */
    private BigDecimal receivedQty;

    /**
     * 含税采购单价
     */
    private BigDecimal price;

    /**
     * 税率百分比
     */
    private BigDecimal taxRate;

    /**
     * 含税采购金额
     */
    private BigDecimal amount;

    /**
     * 采购税额
     */
    private BigDecimal taxAmount;

    /**
     * 不含税采购金额
     */
    private BigDecimal netAmount;
}

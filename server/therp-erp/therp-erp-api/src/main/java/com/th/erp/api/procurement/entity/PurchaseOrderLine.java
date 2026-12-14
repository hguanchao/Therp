package com.th.erp.api.procurement.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 采购订单明细
 */
@Data
@TableName("pur_order_line")
@EqualsAndHashCode(callSuper = true)
public class PurchaseOrderLine extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long orderId;

    private Integer lineNo;

    private Long productId;

    private BigDecimal qty;

    private BigDecimal receivedQty;

    private BigDecimal price;

    private BigDecimal taxRate;

    private BigDecimal amount;

    private BigDecimal taxAmount;

    private BigDecimal netAmount;
}

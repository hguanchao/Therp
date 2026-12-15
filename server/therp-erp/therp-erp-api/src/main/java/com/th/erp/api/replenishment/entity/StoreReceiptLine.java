package com.th.erp.api.replenishment.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 门店收货明细
 */
@Data
@TableName("rpl_receipt_line")
@EqualsAndHashCode(callSuper = true)
public class StoreReceiptLine extends BaseEntity implements Serializable {

    /**
     * 数据id
     */
    @TableId
    private Long id;

    /**
     * 收货单id
     */
    private Long receiptId;

    /**
     * 行号
     */
    private Integer lineNo;

    /**
     * 调拨明细id
     */
    private Long transferLineId;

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
     * 差异数量
     */
    private BigDecimal diffQty;

    /**
     * 差异原因
     */
    private Integer diffReason;
}

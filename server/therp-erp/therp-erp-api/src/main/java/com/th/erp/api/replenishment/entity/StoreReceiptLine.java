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

    @TableId
    private Long id;

    private Long receiptId;

    private Integer lineNo;

    private Long transferLineId;

    private Long productId;

    private Long batchId;

    private BigDecimal qty;

    private BigDecimal diffQty;

    private Integer diffReason;
}

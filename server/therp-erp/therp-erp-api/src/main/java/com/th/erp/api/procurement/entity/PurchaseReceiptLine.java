package com.th.erp.api.procurement.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 采购收货明细
 */
@Data
@TableName("pur_receipt_line")
@EqualsAndHashCode(callSuper = true)
public class PurchaseReceiptLine extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long receiptId;

    private Integer lineNo;

    private Long orderLineId;

    private Long productId;

    private BigDecimal qty;

    private String batchNo;

    private Date productionDate;

    private Date expiryDate;

    private Integer acceptanceResult;

    private BigDecimal price;

    private BigDecimal taxRate;

    private BigDecimal amount;

    private BigDecimal taxAmount;

    private BigDecimal netAmount;
}

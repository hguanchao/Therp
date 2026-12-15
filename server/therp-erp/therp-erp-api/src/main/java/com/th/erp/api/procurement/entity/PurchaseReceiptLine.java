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
 * 采购收货明细、批次和验收结果
 */
@Data
@TableName("pur_receipt_line")
@EqualsAndHashCode(callSuper = true)
public class PurchaseReceiptLine extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 采购收货单id
     */
    private Long receiptId;

    /**
     * 单据行号
     */
    private Integer lineNo;

    /**
     * 采购订单明细id
     */
    private Long orderLineId;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * 数量
     */
    private BigDecimal qty;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 生产日期
     */
    private Date productionDate;

    /**
     * 到期日期
     */
    private Date expiryDate;

    /**
     * 验收结果 1=合格 2=不合格
     */
    private Integer acceptanceResult;

    /**
     * 采购单价
     */
    private BigDecimal price;

    /**
     * 税率百分比
     */
    private BigDecimal taxRate;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 税额
     */
    private BigDecimal taxAmount;

    /**
     * 不含税净额
     */
    private BigDecimal netAmount;
}

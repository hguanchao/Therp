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
     * 批号
     */
    private String batchNo;

    /**
     * 生产日期
     */
    private Date productionDate;

    /**
     * 有效期至
     */
    private Date expiryDate;

    /**
     * 验收结果
     */
    private Integer acceptanceResult;

    /**
     * 单价
     */
    private BigDecimal price;

    /**
     * 税率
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
     * 不含税金额
     */
    private BigDecimal netAmount;
}

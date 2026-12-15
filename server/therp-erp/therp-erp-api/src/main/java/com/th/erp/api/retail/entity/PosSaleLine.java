package com.th.erp.api.retail.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * POS 销售明细
 */
@Data
@TableName("pos_sale_line")
@EqualsAndHashCode(callSuper = true)
public class PosSaleLine extends BaseEntity implements Serializable {

    /**
     * 数据id
     */
    @TableId
    private Long id;

    /**
     * 销售单id
     */
    private Long saleId;

    /**
     * 行号
     */
    private Integer lineNo;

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
     * 零售价
     */
    private BigDecimal retailPrice;

    /**
     * 不含税金额
     */
    private BigDecimal netAmount;

    /**
     * 税率
     */
    private BigDecimal taxRate;

    /**
     * 税额
     */
    private BigDecimal taxAmount;

    /**
     * 单位成本
     */
    private BigDecimal costUnit;

    /**
     * 成本金额
     */
    private BigDecimal costAmount;
}

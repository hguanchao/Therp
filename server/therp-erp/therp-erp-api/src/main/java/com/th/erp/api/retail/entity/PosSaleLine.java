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

    @TableId
    private Long id;

    private Long saleId;

    private Integer lineNo;

    private Long productId;

    private Long batchId;

    private BigDecimal qty;

    private BigDecimal retailPrice;

    private BigDecimal netAmount;

    private BigDecimal taxRate;

    private BigDecimal taxAmount;

    private BigDecimal costUnit;

    private BigDecimal costAmount;
}

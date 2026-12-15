package com.th.erp.api.retail.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * POS 支付和退款明细
 */
@Data
@TableName("pos_payment")
@EqualsAndHashCode(callSuper = true)
public class PosPayment extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 销售或退货单id
     */
    private Long saleId;

    /**
     * 支付方式 1=现金 2=微信 3=支付宝
     */
    private Integer paymentMethod;

    /**
     * 支付金额
     */
    private BigDecimal amount;

    /**
     * 支付或退款交易流水号
     */
    private String transactionNo;

    /**
     * 支付记录状态 1=有效
     */
    private Integer status;
}

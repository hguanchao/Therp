package com.th.erp.api.retail.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * POS 支付明细
 */
@Data
@TableName("pos_payment")
@EqualsAndHashCode(callSuper = true)
public class PosPayment extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long saleId;

    private Integer paymentMethod;

    private BigDecimal amount;

    private String transactionNo;

    private Integer status;
}

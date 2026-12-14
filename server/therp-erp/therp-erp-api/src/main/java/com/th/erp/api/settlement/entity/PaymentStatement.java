package com.th.erp.api.settlement.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 支付对账流水
 */
@Data
@TableName("set_payment_statement")
@EqualsAndHashCode(callSuper = true)
public class PaymentStatement extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long companyId;

    private Long storeId;

    private Date bizDate;

    private Integer paymentMethod;

    private String transactionNo;

    private BigDecimal amount;

    private String sourceFile;

    private Date importedAt;
}

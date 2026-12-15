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

    /**
     * 数据id
     */
    @TableId
    private Long id;

    /**
     * 公司id
     */
    private Long companyId;

    /**
     * 门店id
     */
    private Long storeId;

    /**
     * 业务日期
     */
    private Date bizDate;

    /**
     * 支付方式
     */
    private Integer paymentMethod;

    /**
     * 交易流水号
     */
    private String transactionNo;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 来源文件
     */
    private String sourceFile;

    /**
     * 导入时间
     */
    private Date importedAt;
}

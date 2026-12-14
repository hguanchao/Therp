package com.th.erp.api.finance.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 会计凭证明细
 */
@Data
@TableName("fin_voucher_line")
@EqualsAndHashCode(callSuper = true)
public class FinVoucherLine extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long voucherId;

    private Integer lineNo;

    private Long accountId;

    private String summary;

    private BigDecimal debit;

    private BigDecimal credit;

    private Long storeId;

    private Long productId;
}

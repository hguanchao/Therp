package com.th.erp.api.finance.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 会计凭证
 */
@Data
@TableName("fin_voucher")
@EqualsAndHashCode(callSuper = true)
public class FinVoucher extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long companyId;

    private String voucherNo;

    private Date voucherDate;

    private String period;

    private Integer sourceType;

    private Long sourceId;

    private Integer status;

    private BigDecimal totalDebit;

    private BigDecimal totalCredit;

    private Date postedAt;

    private Long postedBy;

    private Long reversedVoucherId;

    private Integer version;
}

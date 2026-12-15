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

    /**
     * 数据id
     */
    @TableId
    private Long id;

    /**
     * 凭证id
     */
    private Long voucherId;

    /**
     * 行号
     */
    private Integer lineNo;

    /**
     * 科目id
     */
    private Long accountId;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 借方金额
     */
    private BigDecimal debit;

    /**
     * 贷方金额
     */
    private BigDecimal credit;

    /**
     * 门店id
     */
    private Long storeId;

    /**
     * 商品id
     */
    private Long productId;
}

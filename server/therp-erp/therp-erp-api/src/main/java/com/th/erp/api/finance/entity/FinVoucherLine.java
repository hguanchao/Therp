package com.th.erp.api.finance.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 会计凭证借贷分录
 */
@Data
@TableName("fin_voucher_line")
@EqualsAndHashCode(callSuper = true)
public class FinVoucherLine extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 会计凭证id
     */
    private Long voucherId;

    /**
     * 单据行号
     */
    private Integer lineNo;

    /**
     * 会计科目id
     */
    private Long accountId;

    /**
     * 业务摘要或凭证分录摘要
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

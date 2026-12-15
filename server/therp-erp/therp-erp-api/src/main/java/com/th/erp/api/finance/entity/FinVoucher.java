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

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 所属公司id
     */
    private Long companyId;

    /**
     * 会计凭证号
     */
    private String voucherNo;

    /**
     * 凭证日期
     */
    private Date voucherDate;

    /**
     * 会计期间
     */
    private String period;

    /**
     * 来源类型 1=采购收货 2=日结 3=凭证红冲
     */
    private Integer sourceType;

    /**
     * 来源业务单据id
     */
    private Long sourceId;

    /**
     * 凭证状态 1=草稿 2=已过账 3=已红冲 4=已取消
     */
    private Integer status;

    /**
     * 借方合计金额
     */
    private BigDecimal totalDebit;

    /**
     * 贷方合计金额
     */
    private BigDecimal totalCredit;

    /**
     * 过账或记账时间
     */
    private Date postedAt;

    /**
     * 过账或记账人ID
     */
    private Long postedBy;

    /**
     * 被当前红字凭证冲销的原凭证id
     */
    private Long reversedVoucherId;

    /**
     * 乐观锁版本号
     */
    private Integer version;
}

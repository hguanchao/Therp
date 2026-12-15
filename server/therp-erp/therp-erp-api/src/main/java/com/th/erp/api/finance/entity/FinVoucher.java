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
     * 数据id
     */
    @TableId
    private Long id;

    /**
     * 公司id
     */
    private Long companyId;

    /**
     * 凭证号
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
     * 来源类型
     */
    private Integer sourceType;

    /**
     * 来源业务id
     */
    private Long sourceId;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 借方合计
     */
    private BigDecimal totalDebit;

    /**
     * 贷方合计
     */
    private BigDecimal totalCredit;

    /**
     * 过账时间
     */
    private Date postedAt;

    /**
     * 过账人
     */
    private Long postedBy;

    /**
     * 冲销凭证id
     */
    private Long reversedVoucherId;

    /**
     * 版本号
     */
    private Integer version;
}

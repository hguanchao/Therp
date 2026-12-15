package com.th.erp.api.finance.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 会计期间
 */
@Data
@TableName("fin_period")
@EqualsAndHashCode(callSuper = true)
public class FinPeriod extends BaseEntity implements Serializable {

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
     * 会计期间
     */
    private String period;

    /**
     * 期间状态 1=开启 2=关闭
     */
    private Integer status;

    /**
     * 关闭人ID
     */
    private Long closedBy;

    /**
     * 关闭时间
     */
    private Date closedAt;
}

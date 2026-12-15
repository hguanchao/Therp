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
     * 数据id
     */
    @TableId
    private Long id;

    /**
     * 公司id
     */
    private Long companyId;

    /**
     * 会计期间
     */
    private String period;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 关账人
     */
    private Long closedBy;

    /**
     * 关班时间
     */
    private Date closedAt;
}

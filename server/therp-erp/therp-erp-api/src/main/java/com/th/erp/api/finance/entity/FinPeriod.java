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

    @TableId
    private Long id;

    private Long companyId;

    private String period;

    private Integer status;

    private Long closedBy;

    private Date closedAt;
}

package com.th.erp.api.finance.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 记账规则
 */
@Data
@TableName("fin_rule")
@EqualsAndHashCode(callSuper = true)
public class FinRule extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long companyId;

    private Integer bizType;

    private Long debitAccountId;

    private Long creditAccountId;

    private Integer status;

    private String remark;
}

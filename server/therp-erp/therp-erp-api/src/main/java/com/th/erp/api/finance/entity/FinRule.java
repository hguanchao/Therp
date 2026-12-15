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
     * 业务类型
     */
    private Integer bizType;

    /**
     * 借方科目id
     */
    private Long debitAccountId;

    /**
     * 贷方科目id
     */
    private Long creditAccountId;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}

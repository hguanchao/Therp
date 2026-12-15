package com.th.erp.api.finance.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 业务单据记账规则
 */
@Data
@TableName("fin_rule")
@EqualsAndHashCode(callSuper = true)
public class FinRule extends BaseEntity implements Serializable {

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
     * 业务类型 1=采购入库 2=销售收入 3=销售成本 4=现金差异 5=支付渠道差异
     */
    private Integer bizType;

    /**
     * 借方会计科目id
     */
    private Long debitAccountId;

    /**
     * 贷方会计科目id
     */
    private Long creditAccountId;

    /**
     * 状态 0=停用 1=启用
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}

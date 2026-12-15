package com.th.erp.api.finance.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 会计科目
 */
@Data
@TableName("fin_account")
@EqualsAndHashCode(callSuper = true)
public class FinAccount extends BaseEntity implements Serializable {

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
     * 会计科目编码
     */
    private String code;

    /**
     * 名称
     */
    private String name;

    /**
     * 科目类别 1=资产 2=负债 3=权益 4=成本 5=损益
     */
    private Integer category;

    /**
     * 余额方向 1=借方 2=贷方
     */
    private Integer direction;

    /**
     * 是否末级科目 0=否 1=是
     */
    private Integer isLeaf;

    /**
     * 状态 0=停用 1=启用
     */
    private Integer status;
}

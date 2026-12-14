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

    @TableId
    private Long id;

    private Long companyId;

    private String code;

    private String name;

    private Integer category;

    private Integer direction;

    private Integer isLeaf;

    private Integer status;
}

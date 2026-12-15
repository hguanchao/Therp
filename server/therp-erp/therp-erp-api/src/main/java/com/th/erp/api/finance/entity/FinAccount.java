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
     * 数据id
     */
    @TableId
    private Long id;

    /**
     * 公司id
     */
    private Long companyId;

    /**
     * 编码
     */
    private String code;

    /**
     * 名称
     */
    private String name;

    /**
     * 分类
     */
    private Integer category;

    /**
     * 余额方向
     */
    private Integer direction;

    /**
     * 是否末级
     */
    private Integer isLeaf;

    /**
     * 状态
     */
    private Integer status;
}

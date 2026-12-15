package com.th.erp.api.platform.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * ERP 单据序列
 */
@Data
@TableName("ep_sequence")
@EqualsAndHashCode(callSuper = true)
public class Sequence extends BaseEntity implements Serializable {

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
     * 序列类型
     */
    private Integer seqType;

    /**
     * 会计期间
     */
    private String period;

    /**
     * 当前值
     */
    private Long currentValue;
}

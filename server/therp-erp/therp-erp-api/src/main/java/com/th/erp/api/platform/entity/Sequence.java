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

    @TableId
    private Long id;

    private Long companyId;

    private Integer seqType;

    private String period;

    private Long currentValue;
}

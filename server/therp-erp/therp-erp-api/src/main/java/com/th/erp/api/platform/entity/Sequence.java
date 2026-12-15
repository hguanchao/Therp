package com.th.erp.api.platform.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 业务单号序列
 */
@Data
@TableName("ep_sequence")
@EqualsAndHashCode(callSuper = true)
public class Sequence extends BaseEntity implements Serializable {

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
     * 序列类型 1=采购订单 2=采购收货 3=补货申请 4=调拨单 5=门店收货 6=POS班次 7=POS销售 8=库存流水 9=凭证 10=库存调整
     */
    private Integer seqType;

    /**
     * 序列周期
     */
    private String period;

    /**
     * 当前已分配的最大序号
     */
    private Long currentValue;
}

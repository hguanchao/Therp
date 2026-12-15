package com.th.erp.api.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 库存调整单
 */
@Data
@TableName("inv_adjust")
@EqualsAndHashCode(callSuper = true)
public class InventoryAdjust extends BaseEntity implements Serializable {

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
     * 库存调整单号
     */
    private String adjustNo;

    /**
     * 仓库id
     */
    private Long warehouseId;

    /**
     * 调整类型 1=盘盈 2=盘亏 3=报损
     */
    private Integer adjustType;

    /**
     * 调整日期
     */
    private Date adjustDate;

    /**
     * 单据状态 1=草稿 2=已过账 3=已取消
     */
    private Integer status;

    /**
     * 调整原因
     */
    private String reason;

    /**
     * 过账人ID
     */
    private Long postedBy;

    /**
     * 过账时间
     */
    private Date postedAt;

    /**
     * 乐观锁版本号
     */
    private Integer version;
}

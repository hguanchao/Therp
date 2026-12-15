package com.th.erp.api.replenishment.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 库存调拨单
 */
@Data
@TableName("inv_transfer")
@EqualsAndHashCode(callSuper = true)
public class InventoryTransfer extends BaseEntity implements Serializable {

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
     * 调拨单号
     */
    private String transferNo;

    /**
     * 来源补货申请id
     */
    private Long requestId;

    /**
     * 调出仓库id
     */
    private Long fromWarehouseId;

    /**
     * 调入门店id
     */
    private Long toStoreId;

    /**
     * 调入仓库id
     */
    private Long toWarehouseId;

    /**
     * 调拨状态 1=已创建 2=已发货 3=部分收货 4=已收货 5=已关闭
     */
    private Integer status;

    /**
     * 调拨发货业务日期
     */
    private Date shipDate;

    /**
     * 发货人ID
     */
    private Long shippedBy;

    /**
     * 发货时间
     */
    private Date shippedAt;

    /**
     * 备注
     */
    private String remark;

    /**
     * 乐观锁版本号
     */
    private Integer version;
}

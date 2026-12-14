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

    @TableId
    private Long id;

    private Long companyId;

    private String transferNo;

    private Long requestId;

    private Long fromWarehouseId;

    private Long toStoreId;

    private Long toWarehouseId;

    private Integer status;

    private Date shipDate;

    private Long shippedBy;

    private Date shippedAt;

    private String remark;

    private Integer version;
}

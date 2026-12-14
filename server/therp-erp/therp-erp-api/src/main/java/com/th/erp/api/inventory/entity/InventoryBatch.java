package com.th.erp.api.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 库存批次
 */
@Data
@TableName("inv_batch")
@EqualsAndHashCode(callSuper = true)
public class InventoryBatch extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long companyId;

    private Long warehouseId;

    private Long productId;

    private String batchNo;

    private Date productionDate;

    private Date expiryDate;

    private Integer status;
}

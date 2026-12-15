package com.th.erp.api.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 库存批次及效期
 */
@Data
@TableName("inv_batch")
@EqualsAndHashCode(callSuper = true)
public class InventoryBatch extends BaseEntity implements Serializable {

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
     * 仓库id
     */
    private Long warehouseId;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 生产日期
     */
    private Date productionDate;

    /**
     * 有效期至
     */
    private Date expiryDate;

    /**
     * 批次状态 1=正常 0=停用
     */
    private Integer status;
}

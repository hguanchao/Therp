package com.th.erp.api.masterdata.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品条码及包装单位换算
 */
@Data
@TableName("md_product_barcode")
@EqualsAndHashCode(callSuper = true)
public class ProductBarcode extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * 商品条码
     */
    private String barcode;

    /**
     * 包装单位
     */
    private String unit;

    /**
     * 包装单位换算率
     */
    private BigDecimal conversionRate;

    /**
     * 状态 0=停用 1=启用
     */
    private Integer status;
}

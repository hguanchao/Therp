package com.th.erp.api.masterdata.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 门店可售商品、零售价及生效期间
 */
@Data
@TableName("md_store_product")
@EqualsAndHashCode(callSuper = true)
public class StoreProduct extends BaseEntity implements Serializable {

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
     * 门店id
     */
    private Long storeId;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * 门店零售价
     */
    private BigDecimal retailPrice;

    /**
     * 价格生效开始时间
     */
    private Date effectiveStart;

    /**
     * 价格生效结束时间
     */
    private Date effectiveEnd;

    /**
     * 状态 0=停售 1=上架
     */
    private Integer status;
}

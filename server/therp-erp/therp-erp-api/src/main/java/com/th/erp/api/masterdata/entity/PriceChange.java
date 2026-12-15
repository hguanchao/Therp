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
 * 门店商品调价申请
 */
@Data
@TableName("md_price_change")
@EqualsAndHashCode(callSuper = true)
public class PriceChange extends BaseEntity implements Serializable {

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
     * 门店id
     */
    private Long storeId;

    /**
     * 门店商品id
     */
    private Long storeProductId;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * 原价
     */
    private BigDecimal oldPrice;

    /**
     * 新价
     */
    private BigDecimal newPrice;

    /**
     * 生效时间
     */
    private Date effectiveTime;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 原因
     */
    private String reason;

    /**
     * 执行人
     */
    private Long appliedBy;

    /**
     * 审批人
     */
    private Long approvedBy;

    /**
     * 审批时间
     */
    private Date approvedAt;
}

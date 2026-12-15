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
 * 门店零售调价申请与生效记录
 */
@Data
@TableName("md_price_change")
@EqualsAndHashCode(callSuper = true)
public class PriceChange extends BaseEntity implements Serializable {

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
     * 门店商品id
     */
    private Long storeProductId;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * 调价前零售价
     */
    private BigDecimal oldPrice;

    /**
     * 申请的新零售价
     */
    private BigDecimal newPrice;

    /**
     * 计划生效时间
     */
    private Date effectiveTime;

    /**
     * 调价状态 1=草稿 2=已提交 3=已通过 4=已驳回 5=已取消
     */
    private Integer status;

    /**
     * 原因或说明
     */
    private String reason;

    /**
     * 申请人ID
     */
    private Long appliedBy;

    /**
     * 审批人ID
     */
    private Long approvedBy;

    /**
     * 审批时间
     */
    private Date approvedAt;
}

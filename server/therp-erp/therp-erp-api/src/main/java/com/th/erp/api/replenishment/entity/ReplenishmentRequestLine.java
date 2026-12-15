package com.th.erp.api.replenishment.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 补货申请商品明细
 */
@Data
@TableName("rpl_request_line")
@EqualsAndHashCode(callSuper = true)
public class ReplenishmentRequestLine extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 补货申请id
     */
    private Long requestId;

    /**
     * 单据行号
     */
    private Integer lineNo;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * 提交时门店当前可用库存快照
     */
    private BigDecimal currentQty;

    /**
     * 提交时门店在途库存快照
     */
    private BigDecimal inTransitQty;

    /**
     * 按目标库存减当前库存和在途库存计算的建议补货量
     */
    private BigDecimal suggestedQty;

    /**
     * 申请数量
     */
    private BigDecimal requestQty;

    /**
     * 审批通过数量
     */
    private BigDecimal approvedQty;
}

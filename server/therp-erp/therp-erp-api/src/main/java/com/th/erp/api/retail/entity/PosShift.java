package com.th.erp.api.retail.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * POS 收银班次
 */
@Data
@TableName("pos_shift")
@EqualsAndHashCode(callSuper = true)
public class PosShift extends BaseEntity implements Serializable {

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
     * POS班次号
     */
    private String shiftNo;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 班次状态 1=营业中 2=已关班 3=已日结
     */
    private Integer status;

    /**
     * 开班时录入的备用金
     */
    private BigDecimal openingCash;

    /**
     * 关班时系统计算的应收现金
     */
    private BigDecimal expectedCash;

    /**
     * 关班时录入的实际现金
     */
    private BigDecimal actualCash;

    /**
     * 现金差异
     */
    private BigDecimal cashDiff;

    /**
     * 现金差异原因
     */
    private String cashDiffReason;

    /**
     * 开班时间
     */
    private Date openedAt;

    /**
     * 关闭时间
     */
    private Date closedAt;
}

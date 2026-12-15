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
 * POS 班次
 */
@Data
@TableName("pos_shift")
@EqualsAndHashCode(callSuper = true)
public class PosShift extends BaseEntity implements Serializable {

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
     * 班次号
     */
    private String shiftNo;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 开班现金
     */
    private BigDecimal openingCash;

    /**
     * 应收现金
     */
    private BigDecimal expectedCash;

    /**
     * 实收现金
     */
    private BigDecimal actualCash;

    /**
     * 现金差异
     */
    private BigDecimal cashDiff;

    /**
     * 开班时间
     */
    private Date openedAt;

    /**
     * 关班时间
     */
    private Date closedAt;
}

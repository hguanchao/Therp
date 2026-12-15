package com.th.erp.api.settlement.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 门店日结
 */
@Data
@TableName("set_daily")
@EqualsAndHashCode(callSuper = true)
public class DailySettlement extends BaseEntity implements Serializable {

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
     * 业务日期
     */
    private Date bizDate;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 含税销售额
     */
    private BigDecimal grossSales;

    /**
     * 退货金额
     */
    private BigDecimal returnAmount;

    /**
     * 净销售额
     */
    private BigDecimal netSales;

    /**
     * 税额
     */
    private BigDecimal taxAmount;

    /**
     * 成本金额
     */
    private BigDecimal costAmount;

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
     * 总差异
     */
    private BigDecimal totalDiff;

    /**
     * 凭证id
     */
    private Long voucherId;

    /**
     * 确认人
     */
    private Long confirmedBy;

    /**
     * 确认时间
     */
    private Date confirmedAt;

    /**
     * 版本号
     */
    private Integer version;
}

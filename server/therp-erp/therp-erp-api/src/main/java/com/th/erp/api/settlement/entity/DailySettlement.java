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
 * 门店日结单
 */
@Data
@TableName("set_daily")
@EqualsAndHashCode(callSuper = true)
public class DailySettlement extends BaseEntity implements Serializable {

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
     * 业务日期
     */
    private Date bizDate;

    /**
     * 日结状态 1=待对账 2=对账中 3=差异待审批 4=已确认 5=已过账 6=已反结账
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
     * 系统应收现金
     */
    private BigDecimal expectedCash;

    /**
     * 实收现金
     */
    private BigDecimal actualCash;

    /**
     * 现金差异金额
     */
    private BigDecimal cashDiff;

    /**
     * 各支付方式实际金额与系统应收金额差异合计
     */
    private BigDecimal totalDiff;

    /**
     * 日结生成的会计凭证id
     */
    private Long voucherId;

    /**
     * 确认人ID
     */
    private Long confirmedBy;

    /**
     * 确认时间
     */
    private Date confirmedAt;

    /**
     * 乐观锁版本号
     */
    private Integer version;
}

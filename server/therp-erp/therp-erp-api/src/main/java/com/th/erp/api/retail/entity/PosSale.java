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
 * POS 销售单
 */
@Data
@TableName("pos_sale")
@EqualsAndHashCode(callSuper = true)
public class PosSale extends BaseEntity implements Serializable {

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
     * 班次id
     */
    private Long shiftId;

    /**
     * 销售单号
     */
    private String saleNo;

    /**
     * 客户端销售单id
     */
    private String clientSaleId;

    /**
     * 销售类型
     */
    private Integer saleType;

    /**
     * 原销售单id
     */
    private Long originalSaleId;

    /**
     * 业务日期
     */
    private Date bizDate;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 含税金额
     */
    private BigDecimal grossAmount;

    /**
     * 优惠金额
     */
    private BigDecimal discountAmount;

    /**
     * 不含税金额
     */
    private BigDecimal netAmount;

    /**
     * 税额
     */
    private BigDecimal taxAmount;

    /**
     * 成本金额
     */
    private BigDecimal costAmount;

    /**
     * 离线标记
     */
    private Integer offlineFlag;

    /**
     * 同步状态
     */
    private Integer syncStatus;

    /**
     * 日结id
     */
    private Long dailyId;

    /**
     * 版本号
     */
    private Integer version;
}

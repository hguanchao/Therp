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
 * POS 销售单和退货单
 */
@Data
@TableName("pos_sale")
@EqualsAndHashCode(callSuper = true)
public class PosSale extends BaseEntity implements Serializable {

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
     * POS班次id
     */
    private Long shiftId;

    /**
     * 销售或退货单号
     */
    private String saleNo;

    /**
     * 客户端生成的销售唯一标识
     */
    private String clientSaleId;

    /**
     * 单据类型 1=销售 2=退货
     */
    private Integer saleType;

    /**
     * 退货对应的原销售单id
     */
    private Long originalSaleId;

    /**
     * 业务日期
     */
    private Date bizDate;

    /**
     * 单据状态 1=完成 2=部分退货 3=已全部退货 4=已取消
     */
    private Integer status;

    /**
     * 含税金额
     */
    private BigDecimal grossAmount;

    /**
     * 折扣金额
     */
    private BigDecimal discountAmount;

    /**
     * 不含税净额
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
     * 离线销售标记 0=在线 1=离线
     */
    private Integer offlineFlag;

    /**
     * 离线同步状态 1=待同步 2=已同步 3=库存冲突
     */
    private Integer syncStatus;

    /**
     * 日结单id
     */
    private Long dailyId;

    /**
     * 乐观锁版本号
     */
    private Integer version;
}

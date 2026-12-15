package com.th.erp.api.replenishment.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 补货申请
 */
@Data
@TableName("rpl_request")
@EqualsAndHashCode(callSuper = true)
public class ReplenishmentRequest extends BaseEntity implements Serializable {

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
     * 申请单号
     */
    private String requestNo;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 申请日期
     */
    private Date requestDate;

    /**
     * 备注
     */
    private String remark;

    /**
     * 提交人
     */
    private Long submittedBy;

    /**
     * 提交时间
     */
    private Date submittedAt;

    /**
     * 审批人
     */
    private Long approvedBy;

    /**
     * 审批时间
     */
    private Date approvedAt;

    /**
     * 审批备注
     */
    private String approveRemark;

    /**
     * 版本号
     */
    private Integer version;
}

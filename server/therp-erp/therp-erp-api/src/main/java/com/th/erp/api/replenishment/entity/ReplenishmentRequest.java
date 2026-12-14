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

    @TableId
    private Long id;

    private Long companyId;

    private Long storeId;

    private String requestNo;

    private Integer status;

    private Date requestDate;

    private String remark;

    private Long submittedBy;

    private Date submittedAt;

    private Long approvedBy;

    private Date approvedAt;

    private String approveRemark;

    private Integer version;
}

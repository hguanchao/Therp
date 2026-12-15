package com.th.erp.api.replenishment.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 门店补货申请
 */
@Data
@TableName("rpl_request")
@EqualsAndHashCode(callSuper = true)
public class ReplenishmentRequest extends BaseEntity implements Serializable {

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
     * 补货申请单号
     */
    private String requestNo;

    /**
     * 补货状态 1=草稿 2=已提交 3=已审批 4=已驳回 5=已分配 6=已发货 7=已收货 8=已关闭 9=已取消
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
     * 提交人ID
     */
    private Long submittedBy;

    /**
     * 提交时间
     */
    private Date submittedAt;

    /**
     * 审批人ID
     */
    private Long approvedBy;

    /**
     * 审批时间
     */
    private Date approvedAt;

    /**
     * 审批意见
     */
    private String approveRemark;

    /**
     * 乐观锁版本号
     */
    private Integer version;
}

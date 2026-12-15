package com.th.erp.api.platform.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import com.th.erp.api.common.typehandler.JsonbTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * ERP 审计日志
 */
@Data
@TableName("ep_audit_log")
@EqualsAndHashCode(callSuper = true)
public class AuditLog extends BaseEntity implements Serializable {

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
     * 用户id
     */
    private Long userId;

    /**
     * 业务类型
     */
    private Integer bizType;

    /**
     * 业务id
     */
    private Long bizId;

    /**
     * 动作
     */
    private Integer action;

    /**
     * 变更前JSON
     */
    @TableField(typeHandler = JsonbTypeHandler.class)
    private String beforeJson;

    /**
     * 变更后JSON
     */
    @TableField(typeHandler = JsonbTypeHandler.class)
    private String afterJson;

    /**
     * IP地址
     */
    private String ip;

    /**
     * 用户代理
     */
    private String userAgent;

    /**
     * 请求id
     */
    private String requestId;

    /**
     * 链路id
     */
    private String traceId;
}

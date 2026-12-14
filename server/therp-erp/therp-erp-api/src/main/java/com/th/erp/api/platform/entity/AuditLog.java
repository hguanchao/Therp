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

    @TableId
    private Long id;

    private Long companyId;

    private Long storeId;

    private Long userId;

    private Integer bizType;

    private Long bizId;

    private Integer action;

    @TableField(typeHandler = JsonbTypeHandler.class)
    private String beforeJson;

    @TableField(typeHandler = JsonbTypeHandler.class)
    private String afterJson;

    private String ip;

    private String userAgent;

    private String requestId;

    private String traceId;
}

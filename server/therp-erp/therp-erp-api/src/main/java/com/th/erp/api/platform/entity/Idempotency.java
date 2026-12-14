package com.th.erp.api.platform.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import com.th.erp.api.common.typehandler.JsonbTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * ERP 幂等记录
 */
@Data
@TableName("ep_idempotency")
@EqualsAndHashCode(callSuper = true)
public class Idempotency extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long companyId;

    private String idemKey;

    private Integer bizType;

    private String requestHash;

    @TableField(typeHandler = JsonbTypeHandler.class)
    private String responseJson;

    private Integer status;

    private Date expiresAt;
}

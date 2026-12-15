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
     * 幂等键
     */
    private String idemKey;

    /**
     * 业务类型
     */
    private Integer bizType;

    /**
     * 请求摘要hash
     */
    private String requestHash;

    /**
     * 响应JSON
     */
    @TableField(typeHandler = JsonbTypeHandler.class)
    private String responseJson;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 过期时间
     */
    private Date expiresAt;
}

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
 * 幂等请求与响应记录
 */
@Data
@TableName("ep_idempotency")
@EqualsAndHashCode(callSuper = true)
public class Idempotency extends BaseEntity implements Serializable {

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
     * 业务幂等键
     */
    private String idemKey;

    /**
     * 业务类型码
     */
    private Integer bizType;

    /**
     * 请求内容哈希
     */
    private String requestHash;

    /**
     * 幂等请求首次响应JSON
     */
    @TableField(typeHandler = JsonbTypeHandler.class)
    private String responseJson;

    /**
     * 幂等处理状态 1=处理中 2=成功 3=失败
     */
    private Integer status;

    /**
     * 过期时间
     */
    private Date expiresAt;
}

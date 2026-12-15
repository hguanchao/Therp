package com.th.erp.api.ai.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import com.th.erp.api.common.typehandler.JsonbTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * AI 建议
 */
@Data
@TableName("ai_suggestion")
@EqualsAndHashCode(callSuper = true)
public class AiSuggestion extends BaseEntity implements Serializable {

    /**
     * 数据id
     */
    @TableId
    private Long id;

    /**
     * 场景
     */
    private Integer scene;
    /**
     * 业务类型
     */
    private Integer bizType;
    /**
     * 业务id
     */
    private Long bizId;

    /**
     * 建议JSON
     */
    @TableField(typeHandler = JsonbTypeHandler.class)
    private String suggestionJson;

    /**
     * 置信度
     */
    private BigDecimal confidence;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 采纳人
     */
    private Long acceptedBy;
    /**
     * 采纳时间
     */
    private Date acceptedAt;
    /**
     * 过期时间
     */
    private Date expiresAt;
}

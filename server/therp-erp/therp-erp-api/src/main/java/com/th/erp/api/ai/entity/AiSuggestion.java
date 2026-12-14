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

    @TableId
    private Long id;

    private Integer scene;
    private Integer bizType;
    private Long bizId;

    @TableField(typeHandler = JsonbTypeHandler.class)
    private String suggestionJson;

    private BigDecimal confidence;
    private Integer status;
    private Long acceptedBy;
    private Date acceptedAt;
    private Date expiresAt;
}

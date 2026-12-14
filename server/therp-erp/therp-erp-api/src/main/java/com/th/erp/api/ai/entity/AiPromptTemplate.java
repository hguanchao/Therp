package com.th.erp.api.ai.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import com.th.erp.api.common.typehandler.JsonbTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * AI 提示词模板
 */
@Data
@TableName("ai_prompt_template")
@EqualsAndHashCode(callSuper = true)
public class AiPromptTemplate extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Integer scene;
    private String version;
    private String systemPrompt;
    private String userTemplate;

    @TableField(typeHandler = JsonbTypeHandler.class)
    private String outputSchema;

    private Integer status;
}

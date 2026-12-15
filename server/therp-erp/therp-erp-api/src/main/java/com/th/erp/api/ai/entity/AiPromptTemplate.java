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
 * AI 场景提示词模板
 */
@Data
@TableName("ai_prompt_template")
@EqualsAndHashCode(callSuper = true)
public class AiPromptTemplate extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * AI场景 1=收货识别 2=补货建议 3=日结异常 4=报表问数 5=凭证建议
     */
    private Integer scene;

    /**
     * 乐观锁版本号
     */
    private String version;

    /**
     * 系统提示词
     */
    private String systemPrompt;

    /**
     * 用户提示词模板
     */
    private String userTemplate;

    /**
     * AI结构化输出JSON Schema
     */
    @TableField(typeHandler = JsonbTypeHandler.class)
    private String outputSchema;

    /**
     * 模板状态 0=停用 1=启用
     */
    private Integer status;
}

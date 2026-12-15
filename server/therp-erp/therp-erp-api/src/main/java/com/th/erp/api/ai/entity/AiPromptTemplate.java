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
     * 版本号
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
     * 输出结构定义
     */
    @TableField(typeHandler = JsonbTypeHandler.class)
    private String outputSchema;

    /**
     * 状态
     */
    private Integer status;
}

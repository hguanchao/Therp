package com.th.erp.api.ai.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * AI 模型配置
 */
@Data
@TableName("ai_model_config")
@EqualsAndHashCode(callSuper = true)
public class AiModelConfig extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Integer scene;
    private String version;
    private String provider;
    private String modelCode;
    private String baseUrlRef;
    private String apiKeyRef;
    private String promptVersion;
    private Integer timeoutMs;
    private Integer maxTokens;
    private BigDecimal temperature;
    private BigDecimal confidenceThreshold;
    private Long dailyTokenLimit;
    private Integer status;
}

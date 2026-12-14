package com.th.erp.api.ai.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * AI 模型配置参数
 */
@Data
public class AiModelConfigDTO {

    private Long id;

    @NotNull(message = "场景不能为空")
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

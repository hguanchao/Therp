package com.th.erp.api.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * AI 建议拒绝参数
 */
@Data
@Schema(description = "AI建议拒绝参数")
public class AiSuggestionRejectDTO {

    @NotBlank(message = "拒绝原因不能为空")
    @Schema(description = "拒绝原因")
    private String reason;
}

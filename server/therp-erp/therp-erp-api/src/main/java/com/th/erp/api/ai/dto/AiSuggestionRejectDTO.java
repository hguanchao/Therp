package com.th.erp.api.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * AI 建议拒绝参数
 */
@Data
public class AiSuggestionRejectDTO {

    @NotBlank(message = "拒绝原因不能为空")
    private String reason;
}

package com.th.erp.api.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * AI 建议反馈参数
 */
@Data
@Schema(description = "AiFeedback")
public class AiFeedbackDTO {

    @NotNull(message = "建议不能为空")
    @Schema(description = "suggestionid")
    private Long suggestionId;

    @NotNull(message = "反馈动作不能为空")
    @Schema(description = "action")
    private Integer action;

    @Schema(description = "reason")
    private String reason;

    @Min(value = 1, message = "评分不能小于1")
    @Max(value = 5, message = "评分不能大于5")
    @Schema(description = "score")
    private Integer score;
}

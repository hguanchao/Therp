package com.th.erp.api.ai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * AI 建议反馈参数
 */
@Data
public class AiFeedbackDTO {

    @NotNull(message = "建议不能为空")
    private Long suggestionId;

    @NotNull(message = "反馈动作不能为空")
    private Integer action;

    private String reason;

    @Min(value = 1, message = "评分不能小于1")
    @Max(value = 5, message = "评分不能大于5")
    private Integer score;
}

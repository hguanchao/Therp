package com.th.erp.api.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * AI 报表问数参数
 */
@Data
@Schema(description = "AI 报表问数")
public class AiReportQueryDTO {

    @NotBlank(message = "问题不能为空")
    @Schema(description = "question")
    private String question;
}

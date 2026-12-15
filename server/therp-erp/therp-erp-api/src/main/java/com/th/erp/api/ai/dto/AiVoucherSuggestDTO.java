package com.th.erp.api.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * AI 凭证科目建议参数
 */
@Data
@Schema(description = "AI凭证科目建议参数")
public class AiVoucherSuggestDTO {

    @NotNull(message = "来源类型不能为空")
    @Schema(description = "来源类型")
    private Integer sourceType;

    @NotNull(message = "来源单据不能为空")
    @Schema(description = "来源业务单据id")
    private Long sourceId;
}

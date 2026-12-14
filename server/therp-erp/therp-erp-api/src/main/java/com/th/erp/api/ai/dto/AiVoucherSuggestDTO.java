package com.th.erp.api.ai.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * AI 凭证科目建议参数
 */
@Data
public class AiVoucherSuggestDTO {

    @NotNull(message = "来源类型不能为空")
    private Integer sourceType;

    @NotNull(message = "来源单据不能为空")
    private Long sourceId;
}

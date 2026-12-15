package com.th.erp.api.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 日结异常检测结果
 */
@Data
@Schema(description = "AI日结异常检测结果")
public class AiSettlementAnomalyVO {

    @Schema(description = "日结单id")
    private Long dailyId;
    @Schema(description = "是否降级")
    private Boolean fallback;
    @Schema(description = "AI建议id")
    private Long suggestionId;
    @Schema(description = "风险列表")
    private List<Risk> risks = new ArrayList<>();

    @Data
    @Schema(description = "风险")
    public static class Risk {
        @Schema(description = "风险类型")
        private String type;
        @Schema(description = "风险等级")
        private String level;
        @Schema(description = "风险提示")
        private String message;
        @Schema(description = "处理建议")
        private String suggestion;
    }
}

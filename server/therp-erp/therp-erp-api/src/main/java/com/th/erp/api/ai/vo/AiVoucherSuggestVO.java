package com.th.erp.api.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * AI 凭证科目建议结果
 */
@Data
@Schema(description = "Ai凭证Suggest")
public class AiVoucherSuggestVO {

    @Schema(description = "suggestionid")
    private Long suggestionId;
    @Schema(description = "场景")
    private Integer scene;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "置信度")
    private BigDecimal confidence;
    private List<Line> lines = new ArrayList<>();
    private List<Warning> warnings = new ArrayList<>();

    @Data
    @Schema(description = "明细")
    public static class Line {
        @Schema(description = "账号编码")
        private String accountCode;
        @Schema(description = "账号名称")
        private String accountName;
        @Schema(description = "direction")
        private Integer direction;
        @Schema(description = "金额")
        private BigDecimal amount;
        @Schema(description = "summary")
        private String summary;
    }

    @Data
    @Schema(description = "警告")
    public static class Warning {
        @Schema(description = "field")
        private String field;
        @Schema(description = "编码")
        private String code;
        @Schema(description = "消息")
        private String message;
    }
}

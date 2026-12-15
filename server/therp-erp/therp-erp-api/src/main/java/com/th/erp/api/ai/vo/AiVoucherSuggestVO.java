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
@Schema(description = "AI凭证科目建议结果")
public class AiVoucherSuggestVO {

    @Schema(description = "AI建议id")
    private Long suggestionId;
    @Schema(description = "AI场景")
    private Integer scene;
    @Schema(description = "建议状态")
    private Integer status;
    @Schema(description = "置信度")
    private BigDecimal confidence;
    @Schema(description = "建议分录")
    private List<Line> lines = new ArrayList<>();
    @Schema(description = "校验警告")
    private List<Warning> warnings = new ArrayList<>();

    @Data
    @Schema(description = "明细")
    public static class Line {
        @Schema(description = "会计科目编码")
        private String accountCode;
        @Schema(description = "会计科目名称")
        private String accountName;
        @Schema(description = "余额方向 1=借方 2=贷方")
        private Integer direction;
        @Schema(description = "金额")
        private BigDecimal amount;
        @Schema(description = "摘要")
        private String summary;
    }

    @Data
    @Schema(description = "警告")
    public static class Warning {
        @Schema(description = "字段名")
        private String field;
        @Schema(description = "警告码")
        private String code;
        @Schema(description = "警告信息")
        private String message;
    }
}

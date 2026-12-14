package com.th.erp.api.ai.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * AI 凭证科目建议结果
 */
@Data
public class AiVoucherSuggestVO {

    private Long suggestionId;
    private Integer scene;
    private Integer status;
    private BigDecimal confidence;
    private List<Line> lines = new ArrayList<>();
    private List<Warning> warnings = new ArrayList<>();

    @Data
    public static class Line {
        private String accountCode;
        private String accountName;
        private Integer direction;
        private BigDecimal amount;
        private String summary;
    }

    @Data
    public static class Warning {
        private String field;
        private String code;
        private String message;
    }
}

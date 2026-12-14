package com.th.erp.api.ai.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * AI 收货单识别结果
 */
@Data
public class AiReceiptExtractVO {

    private Long suggestionId;
    private Integer scene;
    private Integer status;
    private BigDecimal confidence;
    private Draft draft = new Draft();
    private List<Warning> warnings = new ArrayList<>();

    @Data
    public static class Draft {
        private String supplierName;
        private String deliveryNoteNo;
        private List<Line> lines = new ArrayList<>();
    }

    @Data
    public static class Line {
        private String productCode;
        private String productName;
        private BigDecimal qty;
        private String batchNo;

        @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
        private Date productionDate;

        @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
        private Date expiryDate;

        private Map<String, BigDecimal> fieldConfidence;
        private BigDecimal confidence;
    }

    @Data
    public static class Warning {
        private String field;
        private String code;
        private String message;
    }
}

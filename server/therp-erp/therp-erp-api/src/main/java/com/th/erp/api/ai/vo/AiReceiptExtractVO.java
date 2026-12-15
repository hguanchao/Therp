package com.th.erp.api.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;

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
@Schema(description = "AiReceiptExtract")
public class AiReceiptExtractVO {

    @Schema(description = "suggestionid")
    private Long suggestionId;
    @Schema(description = "场景")
    private Integer scene;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "置信度")
    private BigDecimal confidence;
    private Draft draft = new Draft();
    private List<Warning> warnings = new ArrayList<>();

    @Data
    @Schema(description = "草稿")
    public static class Draft {
        @Schema(description = "供应商名称")
        private String supplierName;
        @Schema(description = "deliveryNote编号")
        private String deliveryNoteNo;
        private List<Line> lines = new ArrayList<>();
    }

    @Data
    @Schema(description = "明细")
    public static class Line {
        @Schema(description = "商品编码")
        private String productCode;
        @Schema(description = "商品名称")
        private String productName;
        @Schema(description = "数量")
        private BigDecimal qty;
        @Schema(description = "batch编号")
        private String batchNo;

        @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
        @Schema(description = "生产日期")
        private Date productionDate;

        @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
        @Schema(description = "效期")
        private Date expiryDate;

        @Schema(description = "field置信度")
        private Map<String, BigDecimal> fieldConfidence;
        @Schema(description = "置信度")
        private BigDecimal confidence;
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

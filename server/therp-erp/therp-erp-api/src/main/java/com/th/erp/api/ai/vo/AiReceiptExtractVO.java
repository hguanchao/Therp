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
@Schema(description = "AI采购收货单识别结果")
public class AiReceiptExtractVO {

    @Schema(description = "AI建议id")
    private Long suggestionId;
    @Schema(description = "AI场景")
    private Integer scene;
    @Schema(description = "建议状态")
    private Integer status;
    @Schema(description = "置信度")
    private BigDecimal confidence;
    @Schema(description = "识别草稿")
    private Draft draft = new Draft();
    @Schema(description = "校验警告")
    private List<Warning> warnings = new ArrayList<>();

    @Data
    @Schema(description = "草稿")
    public static class Draft {
        @Schema(description = "供应商名称")
        private String supplierName;
        @Schema(description = "随货单号")
        private String deliveryNoteNo;
        @Schema(description = "商品明细")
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
        @Schema(description = "批次号")
        private String batchNo;

        @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
        @Schema(description = "生产日期")
        private Date productionDate;

        @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
        @Schema(description = "有效期至")
        private Date expiryDate;

        @Schema(description = "字段置信度")
        private Map<String, BigDecimal> fieldConfidence;
        @Schema(description = "置信度")
        private BigDecimal confidence;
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

package com.th.erp.biz.ai.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * AI 模型结构化输出
 *
 * <p>这些类型只用于生成 JSON Schema 和反序列化模型结果，不直接作为接口返回对象；
 * 调整字段、类型或必填约束会直接改变模型输出契约。
 */
public final class AiModelResult {

    private AiModelResult() {
    }

    @Data
    @Schema(description = "采购收货单识别结果")
    public static class ReceiptExtract {
        @Schema(description = "识别草稿")
        private Draft draft;
        @Schema(description = "校验警告")
        private List<Warning> warnings;
    }

    @Data
    @Schema(description = "识别草稿")
    public static class Draft {
        @Schema(description = "供应商名称", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
        private String supplierName;
        @Schema(description = "随货单号", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
        private String deliveryNoteNo;
        @Schema(description = "商品明细")
        private List<ReceiptLine> lines;
    }

    @Data
    @Schema(description = "收货商品明细")
    public static class ReceiptLine {
        @Schema(description = "商品编码", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
        private String productCode;
        @Schema(description = "商品名称", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
        private String productName;
        @Schema(description = "数量")
        private BigDecimal qty;
        @Schema(description = "批次号", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
        private String batchNo;
        @Schema(description = "生产日期，格式 yyyy-MM-dd", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
        private String productionDate;
        @Schema(description = "有效期至，格式 yyyy-MM-dd", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
        private String expiryDate;
        @Schema(description = "字段置信度", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
        private Map<String, BigDecimal> fieldConfidence;
        @Schema(description = "行置信度", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
        private BigDecimal confidence;
    }

    @Data
    @Schema(description = "补货建议结果")
    public static class Replenishment {
        @Schema(description = "补货建议明细")
        private List<ReplenishmentItem> items;
    }

    @Data
    @Schema(description = "补货建议明细")
    public static class ReplenishmentItem {
        @Schema(description = "商品ID")
        private Long productId;
        @Schema(description = "建议补货数量")
        private BigDecimal suggestedQty;
        @Schema(description = "建议依据")
        private String reason;
    }

    @Data
    @Schema(description = "报表查询意图")
    public static class ReportQuery {
        @Schema(description = "报表类型：1门店销售、2商品销售、3门店库存、4补货执行、5日结汇总、6门店毛利")
        private Integer reportType;
        @Schema(description = "公司ID")
        private Long companyId;
        @Schema(description = "开始日期，格式 yyyy-MM-dd", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
        private String startDate;
        @Schema(description = "结束日期，格式 yyyy-MM-dd", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
        private String endDate;
        @Schema(description = "门店ID", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
        private Long storeId;
        @Schema(description = "商品ID", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
        private Long productId;
        @Schema(description = "商品分类", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
        private String category;
        @Schema(description = "对比开始日期，格式 yyyy-MM-dd", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
        private String compareStartDate;
        @Schema(description = "对比结束日期，格式 yyyy-MM-dd", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
        private String compareEndDate;
        @Schema(description = "变化阈值，百分比数值", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
        private BigDecimal changeThreshold;
    }

    @Data
    @Schema(description = "凭证分录建议")
    public static class VoucherSuggest {
        @Schema(description = "建议分录")
        private List<VoucherLine> lines;
        @Schema(description = "校验警告")
        private List<Warning> warnings;
    }

    @Data
    @Schema(description = "凭证建议分录")
    public static class VoucherLine {
        @Schema(description = "会计科目编码")
        private String accountCode;
        @Schema(description = "会计科目名称")
        private String accountName;
        @Schema(description = "方向：1借、2贷")
        private Integer direction;
        @Schema(description = "金额")
        private BigDecimal amount;
        @Schema(description = "摘要")
        private String summary;
    }

    @Data
    @Schema(description = "校验警告")
    public static class Warning {
        @Schema(description = "字段名")
        private String field;
        @Schema(description = "警告码")
        private String code;
        @Schema(description = "警告信息")
        private String message;
    }
}

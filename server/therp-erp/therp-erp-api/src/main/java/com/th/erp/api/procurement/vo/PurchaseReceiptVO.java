package com.th.erp.api.procurement.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 采购收货单展示对象
 */
@Data
@Schema(description = "采购Receipt")
public class PurchaseReceiptVO {

    @Schema(description = "id")
    private Long id;
    @Schema(description = "公司id")
    private Long companyId;
    @Schema(description = "receipt编号")
    private String receiptNo;
    @Schema(description = "orderid")
    private Long orderId;
    @Schema(description = "供应商id")
    private Long supplierId;
    @Schema(description = "仓库id")
    private Long warehouseId;
    @Schema(description = "状态")
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "收货日期")
    private Date receiptDate;

    @Schema(description = "备注")
    private String remark;
    @Schema(description = "postedBy")
    private Long postedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "postedAt")
    private Date postedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "明细列表")
    private List<Line> lines;

    @Data
    @Schema(description = "明细")
    public static class Line {
        @Schema(description = "id")
        private Long id;
        @Schema(description = "行号")
        private Integer lineNo;
        @Schema(description = "采购订单明细id")
        private Long orderLineId;
        @Schema(description = "商品id")
        private Long productId;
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

        @Schema(description = "验收结果")
        private Integer acceptanceResult;
        @Schema(description = "价格")
        private BigDecimal price;
        @Schema(description = "税率")
        private BigDecimal taxRate;
        @Schema(description = "金额")
        private BigDecimal amount;
        @Schema(description = "税额")
        private BigDecimal taxAmount;
        @Schema(description = "净额")
        private BigDecimal netAmount;
    }
}

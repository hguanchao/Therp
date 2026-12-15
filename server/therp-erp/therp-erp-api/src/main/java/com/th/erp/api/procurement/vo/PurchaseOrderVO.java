package com.th.erp.api.procurement.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 采购订单展示对象
 */
@Data
@Schema(description = "采购订单")
public class PurchaseOrderVO {

    @Schema(description = "id")
    private Long id;
    @Schema(description = "公司id")
    private Long companyId;
    @Schema(description = "order编号")
    private String orderNo;
    @Schema(description = "供应商id")
    private Long supplierId;
    @Schema(description = "仓库id")
    private Long warehouseId;
    @Schema(description = "状态")
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "订单日期")
    private Date orderDate;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "expected日期")
    private Date expectedDate;

    @Schema(description = "备注")
    private String remark;
    @Schema(description = "submittedBy")
    private Long submittedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "submittedAt")
    private Date submittedAt;

    @Schema(description = "approvedBy")
    private Long approvedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "approvedAt")
    private Date approvedAt;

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
        @Schema(description = "商品id")
        private Long productId;
        @Schema(description = "数量")
        private BigDecimal qty;
        @Schema(description = "received数量")
        private BigDecimal receivedQty;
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

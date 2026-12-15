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

    @Schema(description = "主键id")
    private Long id;
    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "采购订单号")
    private String orderNo;
    @Schema(description = "供应商id")
    private Long supplierId;
    @Schema(description = "仓库id")
    private Long warehouseId;
    @Schema(description = "订单状态 1=草稿 2=已提交 3=已审批 4=部分收货 5=已完成 6=已作废")
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "采购订单业务日期")
    private Date orderDate;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "预计到货日期")
    private Date expectedDate;

    @Schema(description = "备注")
    private String remark;
    @Schema(description = "提交人ID")
    private Long submittedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "提交时间")
    private Date submittedAt;

    @Schema(description = "审批人ID")
    private Long approvedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "审批时间")
    private Date approvedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "明细列表")
    private List<Line> lines;

    @Data
    @Schema(description = "采购订单商品明细")
    public static class Line {
        @Schema(description = "主键id")
        private Long id;
        @Schema(description = "单据行号")
        private Integer lineNo;
        @Schema(description = "商品id")
        private Long productId;
        @Schema(description = "数量")
        private BigDecimal qty;
        @Schema(description = "累计已收货数量")
        private BigDecimal receivedQty;
        @Schema(description = "含税采购单价")
        private BigDecimal price;
        @Schema(description = "税率百分比")
        private BigDecimal taxRate;
        @Schema(description = "含税采购金额")
        private BigDecimal amount;
        @Schema(description = "采购税额")
        private BigDecimal taxAmount;
        @Schema(description = "不含税采购金额")
        private BigDecimal netAmount;
    }
}

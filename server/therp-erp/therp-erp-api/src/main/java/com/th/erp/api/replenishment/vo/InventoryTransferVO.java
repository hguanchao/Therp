package com.th.erp.api.replenishment.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 调拨单展示对象
 */
@Data
@Schema(description = "库存调拨")
public class InventoryTransferVO {

    @Schema(description = "id")
    private Long id;
    @Schema(description = "公司id")
    private Long companyId;
    @Schema(description = "transfer编号")
    private String transferNo;
    @Schema(description = "请求id")
    private Long requestId;
    @Schema(description = "fromWarehouseid")
    private Long fromWarehouseId;
    @Schema(description = "to门店id")
    private Long toStoreId;
    @Schema(description = "toWarehouseid")
    private Long toWarehouseId;
    @Schema(description = "状态")
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "发货日期")
    private Date shipDate;

    @Schema(description = "shippedBy")
    private Long shippedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "shippedAt")
    private Date shippedAt;

    @Schema(description = "备注")
    private String remark;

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
        @Schema(description = "批次id")
        private Long batchId;
        @Schema(description = "数量")
        private BigDecimal qty;
        @Schema(description = "received数量")
        private BigDecimal receivedQty;
        @Schema(description = "unit成本")
        private BigDecimal unitCost;
        @Schema(description = "金额")
        private BigDecimal amount;
    }
}

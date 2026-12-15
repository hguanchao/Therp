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
@Schema(description = "库存调拨单")
public class InventoryTransferVO {

    @Schema(description = "主键id")
    private Long id;
    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "调拨单号")
    private String transferNo;
    @Schema(description = "来源补货申请id")
    private Long requestId;
    @Schema(description = "调出仓库id")
    private Long fromWarehouseId;
    @Schema(description = "调入门店id")
    private Long toStoreId;
    @Schema(description = "调入仓库id")
    private Long toWarehouseId;
    @Schema(description = "调拨状态 1=已创建 2=已发货 3=部分收货 4=已收货 5=已关闭")
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "调拨发货业务日期")
    private Date shipDate;

    @Schema(description = "发货人ID")
    private Long shippedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "发货时间")
    private Date shippedAt;

    @Schema(description = "备注")
    private String remark;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "明细列表")
    private List<Line> lines;

    @Data
    @Schema(description = "调拨出库批次成本明细")
    public static class Line {
        @Schema(description = "主键id")
        private Long id;
        @Schema(description = "单据行号")
        private Integer lineNo;
        @Schema(description = "商品id")
        private Long productId;
        @Schema(description = "出库批次id")
        private Long batchId;
        @Schema(description = "数量")
        private BigDecimal qty;
        @Schema(description = "已收货数量")
        private BigDecimal receivedQty;
        @Schema(description = "收货差异核销数量")
        private BigDecimal diffQty;
        @Schema(description = "调拨结转单位成本")
        private BigDecimal unitCost;
        @Schema(description = "金额")
        private BigDecimal amount;
    }
}

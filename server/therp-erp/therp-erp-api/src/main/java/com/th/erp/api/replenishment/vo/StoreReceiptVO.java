package com.th.erp.api.replenishment.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 门店收货展示对象
 */
@Data
@Schema(description = "门店收货单")
public class StoreReceiptVO {

    @Schema(description = "主键id")
    private Long id;
    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "门店收货单号")
    private String receiptNo;
    @Schema(description = "调拨单id")
    private Long transferId;
    @Schema(description = "门店id")
    private Long storeId;
    @Schema(description = "收货状态 1=草稿 2=已确认 3=已取消 4=差异待审批")
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "收货日期")
    private Date receiptDate;

    @Schema(description = "备注")
    private String remark;
    @Schema(description = "确认人ID")
    private Long confirmedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "确认时间")
    private Date confirmedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "明细列表")
    private List<Line> lines;

    @Data
    @Schema(description = "门店收货明细及差异记录")
    public static class Line {
        @Schema(description = "主键id")
        private Long id;
        @Schema(description = "单据行号")
        private Integer lineNo;
        @Schema(description = "调拨明细id")
        private Long transferLineId;
        @Schema(description = "商品id")
        private Long productId;
        @Schema(description = "库存批次id")
        private Long batchId;
        @Schema(description = "数量")
        private BigDecimal qty;
        @Schema(description = "发货数量减实收数量")
        private BigDecimal diffQty;
        @Schema(description = "差异原因")
        private Integer diffReason;
    }
}

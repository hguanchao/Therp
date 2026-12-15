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
@Schema(description = "门店Receipt")
public class StoreReceiptVO {

    @Schema(description = "id")
    private Long id;
    @Schema(description = "公司id")
    private Long companyId;
    @Schema(description = "receipt编号")
    private String receiptNo;
    @Schema(description = "transferid")
    private Long transferId;
    @Schema(description = "门店id")
    private Long storeId;
    @Schema(description = "状态")
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "收货日期")
    private Date receiptDate;

    @Schema(description = "备注")
    private String remark;
    @Schema(description = "confirmedBy")
    private Long confirmedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "confirmedAt")
    private Date confirmedAt;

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
        @Schema(description = "调拨明细id")
        private Long transferLineId;
        @Schema(description = "商品id")
        private Long productId;
        @Schema(description = "批次id")
        private Long batchId;
        @Schema(description = "数量")
        private BigDecimal qty;
        @Schema(description = "diff数量")
        private BigDecimal diffQty;
        @Schema(description = "diff原因")
        private Integer diffReason;
    }
}

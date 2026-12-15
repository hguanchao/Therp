package com.th.erp.api.replenishment.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 补货申请展示对象
 */
@Data
@Schema(description = "补货申请")
public class ReplenishmentRequestVO {

    @Schema(description = "id")
    private Long id;
    @Schema(description = "公司id")
    private Long companyId;
    @Schema(description = "门店id")
    private Long storeId;
    @Schema(description = "request编号")
    private String requestNo;
    @Schema(description = "状态")
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "申请日期")
    private Date requestDate;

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

    @Schema(description = "approve备注")
    private String approveRemark;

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
        @Schema(description = "current数量")
        private BigDecimal currentQty;
        @Schema(description = "inTransit数量")
        private BigDecimal inTransitQty;
        @Schema(description = "suggested数量")
        private BigDecimal suggestedQty;
        @Schema(description = "request数量")
        private BigDecimal requestQty;
        @Schema(description = "approved数量")
        private BigDecimal approvedQty;
    }
}

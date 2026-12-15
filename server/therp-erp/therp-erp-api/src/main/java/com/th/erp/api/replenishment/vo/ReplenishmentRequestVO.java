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
@Schema(description = "门店补货申请")
public class ReplenishmentRequestVO {

    @Schema(description = "主键id")
    private Long id;
    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "门店id")
    private Long storeId;
    @Schema(description = "补货申请单号")
    private String requestNo;
    @Schema(description = "补货状态 1=草稿 2=已提交 3=已审批 4=已驳回 5=已分配 6=已发货 7=已收货 8=已关闭 9=已取消")
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "申请日期")
    private Date requestDate;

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

    @Schema(description = "审批意见")
    private String approveRemark;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "明细列表")
    private List<Line> lines;

    @Data
    @Schema(description = "补货申请商品明细")
    public static class Line {
        @Schema(description = "主键id")
        private Long id;
        @Schema(description = "单据行号")
        private Integer lineNo;
        @Schema(description = "商品id")
        private Long productId;
        @Schema(description = "提交时门店当前可用库存快照")
        private BigDecimal currentQty;
        @Schema(description = "提交时门店在途库存快照")
        private BigDecimal inTransitQty;
        @Schema(description = "按目标库存减当前库存和在途库存计算的建议补货量")
        private BigDecimal suggestedQty;
        @Schema(description = "申请数量")
        private BigDecimal requestQty;
        @Schema(description = "审批通过数量")
        private BigDecimal approvedQty;
    }
}

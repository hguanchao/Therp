package com.th.erp.api.masterdata.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 调价申请展示对象
 */
@Data
@Schema(description = "门店零售调价申请与生效记录")
public class PriceChangeVO implements Serializable {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "所属公司id")
    private Long companyId;

    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "门店商品id")
    private Long storeProductId;

    @Schema(description = "商品id")
    private Long productId;

    @Schema(description = "调价前零售价")
    private BigDecimal oldPrice;

    @Schema(description = "申请的新零售价")
    private BigDecimal newPrice;

    @Schema(description = "计划生效时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date effectiveTime;

    @Schema(description = "调价状态 1=草稿 2=已提交 3=已通过 4=已驳回 5=已取消")
    private Integer status;

    @Schema(description = "原因或说明")
    private String reason;

    @Schema(description = "申请人ID")
    private Long appliedBy;

    @Schema(description = "审批人ID")
    private Long approvedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "审批时间")
    private Date approvedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "创建时间")
    private Date createTime;
}

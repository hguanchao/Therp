package com.th.erp.api.retail.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * POS 班次展示对象
 */
@Data
@Schema(description = "POS 收银班次")
public class PosShiftVO {

    @Schema(description = "主键id")
    private Long id;
    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "门店id")
    private Long storeId;
    @Schema(description = "POS班次号")
    private String shiftNo;
    @Schema(description = "用户id")
    private Long userId;
    @Schema(description = "班次状态 1=营业中 2=已关班 3=已日结")
    private Integer status;
    @Schema(description = "开班时录入的备用金")
    private BigDecimal openingCash;
    @Schema(description = "关班时系统计算的应收现金")
    private BigDecimal expectedCash;
    @Schema(description = "关班时录入的实际现金")
    private BigDecimal actualCash;
    @Schema(description = "现金差异")
    private BigDecimal cashDiff;
    @Schema(description = "现金差异原因")
    private String cashDiffReason;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "开班时间")
    private Date openedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "关闭时间")
    private Date closedAt;
}

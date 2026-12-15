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
@Schema(description = "PosShift")
public class PosShiftVO {

    @Schema(description = "id")
    private Long id;
    @Schema(description = "公司id")
    private Long companyId;
    @Schema(description = "门店id")
    private Long storeId;
    @Schema(description = "shift编号")
    private String shiftNo;
    @Schema(description = "用户id")
    private Long userId;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "openingCash")
    private BigDecimal openingCash;
    @Schema(description = "expectedCash")
    private BigDecimal expectedCash;
    @Schema(description = "actualCash")
    private BigDecimal actualCash;
    @Schema(description = "cashDiff")
    private BigDecimal cashDiff;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "openedAt")
    private Date openedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "closedAt")
    private Date closedAt;
}

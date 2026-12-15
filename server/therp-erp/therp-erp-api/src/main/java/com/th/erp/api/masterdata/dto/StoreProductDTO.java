package com.th.erp.api.masterdata.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 门店商品编辑参数
 */
@Data
@Schema(description = "门店可售商品、零售价及生效期间")
public class StoreProductDTO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "所属公司id")
    @NotNull(message = "所属公司不能为空")
    private Long companyId;

    @Schema(description = "门店id")
    @NotNull(message = "门店不能为空")
    private Long storeId;

    @Schema(description = "商品id")
    @NotNull(message = "商品不能为空")
    private Long productId;

    @Schema(description = "门店零售价")
    @NotNull(message = "零售价不能为空")
    @DecimalMin(value = "0", message = "零售价不能小于0")
    private BigDecimal retailPrice;

    @Schema(description = "价格生效开始时间")
    @NotNull(message = "生效开始时间不能为空")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date effectiveStart;

    @Schema(description = "价格生效结束时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date effectiveEnd;

    @Schema(description = "状态 0=停售 1=上架")
    private Integer status;
}

package com.th.erp.api.masterdata.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 门店商品调价参数
 */
@Data
@Schema(description = "价格Change")
public class PriceChangeDTO {

    @Schema(description = "id")
    private Long id;

    @NotNull(message = "门店商品不能为空")
    @Schema(description = "store商品id")
    private Long storeProductId;

    @NotNull(message = "新零售价不能为空")
    @DecimalMin(value = "0", message = "新零售价不能小于0")
    @Schema(description = "new价格")
    private BigDecimal newPrice;

    @Schema(description = "生效时间，默认当前时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date effectiveTime;

    @Size(max = 255, message = "调价原因不能超过255个字符")
    @Schema(description = "reason")
    private String reason;
}

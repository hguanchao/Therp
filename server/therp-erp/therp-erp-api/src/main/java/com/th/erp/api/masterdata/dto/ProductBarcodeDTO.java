package com.th.erp.api.masterdata.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品条码编辑参数
 */
@Data
@Schema(description = "商品条码")
public class ProductBarcodeDTO {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "商品id")
    @NotNull(message = "商品不能为空")
    private Long productId;

    @Schema(description = "条码")
    @NotBlank(message = "条码不能为空")
    private String barcode;

    @Schema(description = "包装单位")
    @NotBlank(message = "包装单位不能为空")
    private String unit;

    @Schema(description = "换算率")
    @DecimalMin(value = "0", inclusive = false, message = "换算率必须大于0")
    private BigDecimal conversionRate;

    @Schema(description = "状态")
    private Integer status;
}

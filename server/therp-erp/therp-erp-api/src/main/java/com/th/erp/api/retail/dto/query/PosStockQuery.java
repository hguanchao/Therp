package com.th.erp.api.retail.dto.query;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * POS 库存查询条件
 */
@Data
@Schema(description = "Pos库存")
public class PosStockQuery {

    @NotNull(message = "门店不能为空")
    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "商品id")
    private Long productId;
    @Schema(description = "keyword")
    private String keyword;
    @Schema(description = "仅效期预警")
    private Boolean expiryWarnOnly;
}

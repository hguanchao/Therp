package com.th.erp.api.retail.dto.query;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * POS 商品查询条件
 */
@Data
@Schema(description = "POS商品查询")
public class PosProductQuery {

    @NotNull(message = "门店不能为空")
    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "查询关键字")
    private String keyword;
    @Schema(description = "商品条码")
    private String barcode;
}

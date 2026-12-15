package com.th.erp.api.masterdata.dto.query;

import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品条码查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "商品条码")
public class ProductBarcodeQuery extends Query {

    @Schema(description = "商品id")
    private Long productId;

    @Schema(description = "条码")
    private String barcode;

    @Schema(description = "unit")
    private String unit;

    @Schema(description = "状态")
    private Integer status;
}

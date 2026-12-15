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
@Schema(description = "商品条码及包装单位换算")
public class ProductBarcodeQuery extends Query {

    @Schema(description = "商品id")
    private Long productId;

    @Schema(description = "商品条码")
    private String barcode;

    @Schema(description = "包装单位")
    private String unit;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;
}

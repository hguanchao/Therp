package com.th.erp.api.retail.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import java.math.BigDecimal;

/**
 * POS 商品查询结果
 */
@Data
@Schema(description = "Pos商品")
public class PosProductVO {

    @Schema(description = "商品id")
    private Long productId;
    @Schema(description = "编码")
    private String code;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "spec")
    private String spec;
    @Schema(description = "unit")
    private String unit;
    @Schema(description = "条码")
    private String barcode;
    @Schema(description = "包装单位")
    private String packageUnit;
    @Schema(description = "换算率")
    private BigDecimal conversionRate;
    @Schema(description = "零售价")
    private BigDecimal retailPrice;
    @Schema(description = "税率")
    private BigDecimal taxRate;
    @Schema(description = "batchManaged")
    private Integer batchManaged;
    @Schema(description = "stock数量")
    private BigDecimal stockQty;
    @Schema(description = "saleable")
    private Boolean saleable;
    @Schema(description = "hint")
    private String hint;
    @Schema(description = "商品状态")
    private Integer productStatus;
    @Schema(description = "门店商品状态")
    private Integer storeProductStatus;
    @Schema(description = "价格生效")
    private Boolean effectiveActive;
}

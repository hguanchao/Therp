package com.th.erp.api.retail.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import java.math.BigDecimal;

/**
 * POS 商品查询结果
 */
@Data
@Schema(description = "POS商品")
public class PosProductVO {

    @Schema(description = "商品id")
    private Long productId;
    @Schema(description = "商品编码")
    private String code;
    @Schema(description = "商品名称")
    private String name;
    @Schema(description = "商品规格")
    private String spec;
    @Schema(description = "单位")
    private String unit;
    @Schema(description = "商品条码")
    private String barcode;
    @Schema(description = "包装单位")
    private String packageUnit;
    @Schema(description = "换算率")
    private BigDecimal conversionRate;
    @Schema(description = "零售价")
    private BigDecimal retailPrice;
    @Schema(description = "税率")
    private BigDecimal taxRate;
    @Schema(description = "是否启用批次管理 0=否 1=是")
    private Integer batchManaged;
    @Schema(description = "可用库存数量")
    private BigDecimal stockQty;
    @Schema(description = "是否可销售")
    private Boolean saleable;
    @Schema(description = "提示信息")
    private String hint;
    @Schema(description = "商品状态")
    private Integer productStatus;
    @Schema(description = "门店商品状态")
    private Integer storeProductStatus;
    @Schema(description = "价格是否生效")
    private Boolean effectiveActive;
}

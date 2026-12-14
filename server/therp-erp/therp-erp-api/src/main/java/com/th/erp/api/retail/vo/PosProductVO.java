package com.th.erp.api.retail.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * POS 商品查询结果
 */
@Data
public class PosProductVO {

    private Long productId;
    private String code;
    private String name;
    private String spec;
    private String unit;
    private String barcode;
    private BigDecimal retailPrice;
    private BigDecimal taxRate;
    private Integer batchManaged;
    private BigDecimal stockQty;
    private Boolean saleable;
    private String hint;
}

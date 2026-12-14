package com.th.erp.api.retail.dto.query;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * POS 商品查询条件
 */
@Data
public class PosProductQuery {

    @NotNull(message = "门店不能为空")
    private Long storeId;

    private String keyword;
    private String barcode;
}

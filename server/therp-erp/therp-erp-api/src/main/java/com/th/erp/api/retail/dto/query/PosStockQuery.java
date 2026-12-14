package com.th.erp.api.retail.dto.query;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * POS 库存查询条件
 */
@Data
public class PosStockQuery {

    @NotNull(message = "门店不能为空")
    private Long storeId;

    private Long productId;
    private String keyword;
    private Boolean expiryWarnOnly;
}

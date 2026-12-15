package com.th.erp.api.replenishment.dto.query;

import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 在途库存查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "InTransit")
public class InTransitQuery extends Query {

    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "请求id")
    private Long requestId;

    @Schema(description = "商品id")
    private Long productId;
}

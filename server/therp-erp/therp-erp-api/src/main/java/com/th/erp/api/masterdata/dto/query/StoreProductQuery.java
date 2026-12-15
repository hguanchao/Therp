package com.th.erp.api.masterdata.dto.query;

import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 门店商品查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "门店商品")
public class StoreProductQuery extends Query {

    @Schema(description = "公司id")
    private Long companyId;

    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "商品id")
    private Long productId;

    @Schema(description = "状态")
    private Integer status;
}

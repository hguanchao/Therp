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
@Schema(description = "门店可售商品、零售价及生效期间")
public class StoreProductQuery extends Query {

    @Schema(description = "所属公司id")
    private Long companyId;

    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "商品id")
    private Long productId;

    @Schema(description = "状态 0=停售 1=上架")
    private Integer status;
}

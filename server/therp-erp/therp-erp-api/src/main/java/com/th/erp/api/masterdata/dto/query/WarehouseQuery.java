package com.th.erp.api.masterdata.dto.query;

import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 仓库查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Warehouse")
public class WarehouseQuery extends Query {

    @Schema(description = "公司id")
    private Long companyId;

    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "warehouse类型")
    private Integer warehouseType;

    @Schema(description = "状态")
    private Integer status;
}

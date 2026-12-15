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
@Schema(description = "配送仓和门店仓档案")
public class WarehouseQuery extends Query {

    @Schema(description = "所属公司id")
    private Long companyId;

    @Schema(description = "所属门店id")
    private Long storeId;

    @Schema(description = "仓库编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "仓库类型 1=配送仓 2=门店仓")
    private Integer warehouseType;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;
}

package com.th.erp.api.masterdata.dto.query;

import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "商品档案")
public class ProductQuery extends Query {

    @Schema(description = "商品编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "商品品类")
    private String category;

    @Schema(description = "商品通用名")
    private String genericName;

    @Schema(description = "生产厂家")
    private String manufacturer;

    @Schema(description = "处方类型 0=其他 1=处方药 2=非处方药")
    private Integer prescriptionType;

    @Schema(description = "是否启用批次管理 0=否 1=是")
    private Integer batchManaged;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;
}

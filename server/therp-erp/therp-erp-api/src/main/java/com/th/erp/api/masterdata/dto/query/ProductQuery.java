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
@Schema(description = "商品")
public class ProductQuery extends Query {

    @Schema(description = "编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "商品品类")
    private String category;

    @Schema(description = "generic名称")
    private String genericName;

    @Schema(description = "manufacturer")
    private String manufacturer;

    @Schema(description = "prescription类型")
    private Integer prescriptionType;

    @Schema(description = "batchManaged")
    private Integer batchManaged;

    @Schema(description = "状态")
    private Integer status;
}

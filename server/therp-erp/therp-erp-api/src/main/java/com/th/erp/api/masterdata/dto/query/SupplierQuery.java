package com.th.erp.api.masterdata.dto.query;

import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 供应商查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SupplierQuery extends Query {

    @Schema(description = "供应商编码")
    private String code;

    @Schema(description = "供应商名称")
    private String name;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;
}

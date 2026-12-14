package com.th.erp.api.masterdata.dto.query;

import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 公司查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CompanyQuery extends Query {

    @Schema(description = "公司编码")
    private String code;

    @Schema(description = "公司名称")
    private String name;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;
}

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
@Schema(description = "公司档案")
public class CompanyQuery extends Query {

    @Schema(description = "公司编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;
}

package com.th.erp.api.finance.dto.query;

import io.swagger.v3.oas.annotations.media.Schema;

import com.th.common.jdbc.provider.Query;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 会计科目查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Fin账号")
public class FinAccountQuery extends Query {

    @Schema(description = "公司id")
    private Long companyId;
    @Schema(description = "编码")
    private String code;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "category")
    private Integer category;
    @Schema(description = "状态")
    private Integer status;
}

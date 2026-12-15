package com.th.erp.api.finance.dto.query;

import io.swagger.v3.oas.annotations.media.Schema;

import com.th.common.jdbc.provider.Query;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 记账规则查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "FinRule")
public class FinRuleQuery extends Query {

    @Schema(description = "公司id")
    private Long companyId;
    @Schema(description = "biz类型")
    private Integer bizType;
    @Schema(description = "状态")
    private Integer status;
}

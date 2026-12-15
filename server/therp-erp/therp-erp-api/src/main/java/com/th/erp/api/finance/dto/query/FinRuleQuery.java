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
@Schema(description = "业务单据记账规则")
public class FinRuleQuery extends Query {

    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "业务类型 1=采购入库 2=销售收入 3=销售成本 4=现金差异 5=支付渠道差异")
    private Integer bizType;
    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;
}

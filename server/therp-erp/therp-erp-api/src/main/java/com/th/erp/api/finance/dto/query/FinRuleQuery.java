package com.th.erp.api.finance.dto.query;

import com.th.common.jdbc.provider.Query;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 记账规则查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FinRuleQuery extends Query {

    private Long companyId;
    private Integer bizType;
    private Integer status;
}

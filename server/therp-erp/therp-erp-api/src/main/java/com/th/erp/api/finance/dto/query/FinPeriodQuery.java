package com.th.erp.api.finance.dto.query;

import com.th.common.jdbc.provider.Query;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 会计期间查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FinPeriodQuery extends Query {

    private Long companyId;
    private String period;
    private Integer status;
}

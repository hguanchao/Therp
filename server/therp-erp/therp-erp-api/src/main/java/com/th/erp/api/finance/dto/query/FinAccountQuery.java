package com.th.erp.api.finance.dto.query;

import com.th.common.jdbc.provider.Query;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 会计科目查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FinAccountQuery extends Query {

    private Long companyId;
    private String code;
    private String name;
    private Integer category;
    private Integer status;
}

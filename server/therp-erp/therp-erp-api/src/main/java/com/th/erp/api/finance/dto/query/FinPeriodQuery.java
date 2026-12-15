package com.th.erp.api.finance.dto.query;

import io.swagger.v3.oas.annotations.media.Schema;

import com.th.common.jdbc.provider.Query;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 会计期间查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "FinPeriod")
public class FinPeriodQuery extends Query {

    @Schema(description = "公司id")
    private Long companyId;
    @Schema(description = "period")
    private String period;
    @Schema(description = "状态")
    private Integer status;
}

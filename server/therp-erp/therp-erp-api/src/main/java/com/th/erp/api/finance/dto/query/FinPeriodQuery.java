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
@Schema(description = "会计期间")
public class FinPeriodQuery extends Query {

    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "会计期间")
    private String period;
    @Schema(description = "期间状态 1=开启 2=关闭")
    private Integer status;
}

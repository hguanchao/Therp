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
@Schema(description = "会计科目")
public class FinAccountQuery extends Query {

    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "会计科目编码")
    private String code;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "科目类别 1=资产 2=负债 3=权益 4=成本 5=损益")
    private Integer category;
    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;
}

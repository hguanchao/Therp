package com.th.erp.api.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 记账规则编辑参数
 */
@Data
public class FinRuleDTO {

    private Long id;

    @Schema(description = "所属公司id")
    @NotNull(message = "所属公司不能为空")
    private Long companyId;

    @Schema(description = "业务类型")
    @NotNull(message = "业务类型不能为空")
    private Integer bizType;

    @Schema(description = "借方科目id")
    @NotNull(message = "借方科目不能为空")
    private Long debitAccountId;

    @Schema(description = "贷方科目id")
    @NotNull(message = "贷方科目不能为空")
    private Long creditAccountId;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    private String remark;
}

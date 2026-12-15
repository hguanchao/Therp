package com.th.erp.api.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 记账规则编辑参数
 */
@Data
@Schema(description = "业务单据记账规则")
public class FinRuleDTO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "所属公司id")
    @NotNull(message = "所属公司不能为空")
    private Long companyId;

    @Schema(description = "业务类型 1=采购入库 2=销售收入 3=销售成本 4=现金差异 5=支付渠道差异")
    @NotNull(message = "业务类型不能为空")
    private Integer bizType;

    @Schema(description = "借方会计科目id")
    @NotNull(message = "借方科目不能为空")
    private Long debitAccountId;

    @Schema(description = "贷方会计科目id")
    @NotNull(message = "贷方科目不能为空")
    private Long creditAccountId;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    @Schema(description = "备注")
    private String remark;
}

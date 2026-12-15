package com.th.erp.api.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 会计科目编辑参数
 */
@Data
@Schema(description = "会计科目")
public class FinAccountDTO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "所属公司id")
    @NotNull(message = "所属公司不能为空")
    private Long companyId;

    @Schema(description = "会计科目编码")
    @NotBlank(message = "科目编码不能为空")
    private String code;

    @Schema(description = "名称")
    @NotBlank(message = "科目名称不能为空")
    private String name;

    @Schema(description = "科目类别 1=资产 2=负债 3=权益 4=成本 5=损益")
    @NotNull(message = "科目类别不能为空")
    private Integer category;

    @Schema(description = "余额方向 1=借方 2=贷方")
    @NotNull(message = "余额方向不能为空")
    private Integer direction;

    @Schema(description = "是否末级科目 0=否 1=是")
    private Integer isLeaf;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;
}

package com.th.erp.api.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 会计科目编辑参数
 */
@Data
@Schema(description = "Fin账号")
public class FinAccountDTO {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "所属公司id")
    @NotNull(message = "所属公司不能为空")
    private Long companyId;

    @Schema(description = "科目编码")
    @NotBlank(message = "科目编码不能为空")
    private String code;

    @Schema(description = "科目名称")
    @NotBlank(message = "科目名称不能为空")
    private String name;

    @Schema(description = "科目类别 1=资产 2=负债 3=权益 4=成本 5=损益")
    @NotNull(message = "科目类别不能为空")
    private Integer category;

    @Schema(description = "余额方向 1=借 2=贷")
    @NotNull(message = "余额方向不能为空")
    private Integer direction;

    @Schema(description = "isLeaf")
    private Integer isLeaf;

    @Schema(description = "状态")
    private Integer status;
}

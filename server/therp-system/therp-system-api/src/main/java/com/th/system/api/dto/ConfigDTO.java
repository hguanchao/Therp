package com.th.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "系统参数配置")
public class ConfigDTO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "名称")
    @NotBlank(message = "参数名称不能为空")
    private String name;

    @Schema(description = "参数键名")
    @NotBlank(message = "参数键名不能为空")
    private String code;

    @Schema(description = "参数值")
    @NotBlank(message = "参数值不能为空")
    private String value;

    @Schema(description = "是否系统内置参数 0=否 1=是")
    private Integer isInternal;
}

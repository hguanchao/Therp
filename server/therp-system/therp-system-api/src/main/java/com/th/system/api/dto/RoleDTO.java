package com.th.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@Schema(description = "角色及数据范围")
public class RoleDTO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "角色编码")
    @NotBlank(message = "角色编码不能为空")
    private String code;

    @Schema(description = "名称")
    @NotBlank(message = "角色名称不能为空")
    private String name;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    @Schema(description = "显示排序值")
    private Integer sort;

    @Schema(description = "备注")
    @Size(max = 255, message = "职责描述不能超过 255 个字符")
    private String remark;
}

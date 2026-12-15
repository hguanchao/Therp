package com.th.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "数据字典及字典项")
public class DictDTO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "父字典id")
    private Long parentId;

    @Schema(description = "字典分组编码")
    @NotBlank(message = "字典码不能为空")
    private String code;

    @Schema(description = "字典显示标签")
    @NotBlank(message = "字典标签不能为空")
    private String label;

    @Schema(description = "字典项值")
    private String value;

    @Schema(description = "显示排序值")
    private Integer sort;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;
}

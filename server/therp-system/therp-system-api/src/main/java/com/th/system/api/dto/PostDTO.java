package com.th.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "岗位档案")
public class PostDTO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "租户编码")
    private String tenantId;

    @Schema(description = "业务编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    @Schema(description = "显示排序值")
    private Integer sort;
}

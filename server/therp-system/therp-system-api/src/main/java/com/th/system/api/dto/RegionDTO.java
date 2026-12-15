package com.th.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "行政区域")
public class RegionDTO implements Serializable {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "父区域id")
    private Long parentId;

    @Schema(description = "业务编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "显示排序值")
    private Integer sort;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;
}

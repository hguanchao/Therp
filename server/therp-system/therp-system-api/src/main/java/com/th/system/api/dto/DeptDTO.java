package com.th.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import static com.th.common.core.constant.SysConst.TOP_PARENT_ID;

@Data
@Schema(description = "部门")
public class DeptDTO {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "TOPPARENTid")
    private Long parentId = TOP_PARENT_ID;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;
}
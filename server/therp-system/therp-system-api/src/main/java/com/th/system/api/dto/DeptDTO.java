package com.th.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import static com.th.common.core.constant.SysConst.TOP_PARENT_ID;

@Data
@Schema(description = "组织部门（含公司和门店组织节点）")
public class DeptDTO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "TOPPARENTid")
    private Long parentId = TOP_PARENT_ID;

    @Schema(description = "业务编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    @Schema(description = "显示排序值")
    private Integer sort;
}

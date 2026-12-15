package com.th.erp.api.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import java.io.Serializable;

/**
 * 组织节点查询对象。
 *
 * <p>写入统一走系统模块 IDeptService.save；ERP 只查询 sys_dept 时使用本 VO 接收。
 */
@Data
@Schema(description = "Org部门")
public class OrgDeptVO implements Serializable {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "父级id")
    private Long parentId;

    @Schema(description = "ancestors")
    private String ancestors;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "状态")
    private Integer status;
}

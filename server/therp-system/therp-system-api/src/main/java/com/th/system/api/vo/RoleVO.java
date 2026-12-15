package com.th.system.api.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
@Schema(description = "角色及数据范围")
public class RoleVO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "租户编码")
    private String tenantId;

    @Schema(description = "角色编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    @Schema(description = "数据范围 1=全部数据 2=自定义部门 3=本部门 4=本部门及以下 5=仅本人")
    private Integer dataScope;

    @Schema(description = "显示排序值")
    private Integer sort;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;

    @Schema(description = "deptid集合")
    private List<Long> deptIds;
}

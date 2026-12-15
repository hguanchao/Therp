package com.th.system.api.vo.tree;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.model.node.TreeNode;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = true)
public class DictTree extends TreeNode<DictTree> {

    @Schema(description = "租户编码")
    private String tenantId;

    @Schema(description = "字典分组编码")
    private String code;

    @Schema(description = "字典显示标签")
    private String label;

    @Schema(description = "字典项值")
    private String value;

    @Schema(description = "显示排序值")
    private Integer sort;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}

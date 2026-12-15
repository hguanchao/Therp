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
public class RegionTree extends TreeNode<RegionTree> {

    @Schema(description = "业务编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "显示排序值")
    private Integer sort;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    @Schema(description = "是否叶子节点（无下级区划）")
    private Boolean isLeaf;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}

package com.th.system.api.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
@Schema(description = "数据字典及字典项")
public class DictVO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "父字典id")
    private Long parentId;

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

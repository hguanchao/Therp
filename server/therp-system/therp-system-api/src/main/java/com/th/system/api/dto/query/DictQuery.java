package com.th.system.api.dto.query;

import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "数据字典及字典项")
public class DictQuery extends Query {

    @Schema(description = "父字典id")
    private Long parentId;

    @Schema(description = "字典分组编码")
    private String code;

    @Schema(description = "字典显示标签")
    private String label;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;
}

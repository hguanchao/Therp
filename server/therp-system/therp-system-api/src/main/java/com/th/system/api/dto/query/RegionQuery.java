package com.th.system.api.dto.query;

import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Region")
public class RegionQuery extends Query {

    @Schema(description = "父级id")
    private Long parentId;

    @Schema(description = "名称")
    private String name;

    /**
     * 搜索关键字，匹配区域名称或编码；与 parentId 互斥，不传时跨层级检索，编码前缀可收敛到子树
     */
    @Schema(description = "keyword")
    private String keyword;

    @Schema(description = "状态")
    private Integer status;
}

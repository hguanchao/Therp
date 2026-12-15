package com.th.system.api.dto.query;

import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "岗位档案")
public class PostQuery extends Query {

    @Schema(description = "租户编码")
    private String tenantId;

    @Schema(description = "业务编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;
}

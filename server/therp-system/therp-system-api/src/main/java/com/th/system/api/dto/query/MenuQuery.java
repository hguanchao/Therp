package com.th.system.api.dto.query;

import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "菜单")
public class MenuQuery extends Query {

    @Schema(description = "租户id")
    private String tenantId;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "类型")
    private Integer type;

    @Schema(description = "状态")
    private Integer status;
}

package com.th.system.api.dto.query;

import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "菜单、页面与按钮权限")
public class MenuQuery extends Query {

    @Schema(description = "租户编码")
    private String tenantId;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "菜单类型 0=目录 1=菜单 2=按钮")
    private Integer type;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;
}

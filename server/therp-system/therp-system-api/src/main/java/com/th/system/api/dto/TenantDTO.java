package com.th.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "租户")
public class TenantDTO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "业务编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "状态 0=禁用 1=正常")
    private Integer status;
}

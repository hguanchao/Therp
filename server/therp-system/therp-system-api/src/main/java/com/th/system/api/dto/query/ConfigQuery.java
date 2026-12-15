package com.th.system.api.dto.query;

import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "系统参数配置")
public class ConfigQuery extends Query {

    @Schema(description = "名称")
    private String name;

    @Schema(description = "参数键名")
    private String code;

    @Schema(description = "是否系统内置参数 0=否 1=是")
    private Integer isInternal;
}

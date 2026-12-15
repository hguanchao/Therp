package com.th.system.api.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
@Schema(description = "租户")
public class TenantVO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "业务编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "状态 0=禁用 1=正常")
    private Integer status;

    @Schema(description = "创建人用户id")
    private String createUser;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}

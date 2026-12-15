package com.th.system.api.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
@Schema(description = "系统参数配置")
public class ConfigVO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "参数键名")
    private String code;

    @Schema(description = "参数值")
    private String value;

    @Schema(description = "是否系统内置参数 0=否 1=是")
    private Integer isInternal;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}

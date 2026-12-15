package com.th.system.api.dto.query;

import com.th.common.core.utils.DateUtil;
import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "租户")
public class TenantQuery extends Query {

    @Schema(description = "业务编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "状态 0=禁用 1=正常")
    private Integer status;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date[] createTime;
}

package com.th.system.api.dto.query;

import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户")
public class UserQuery extends Query {

    @Schema(description = "租户id")
    private String tenantId;

    @Schema(description = "id集合")
    private List<Long> ids;

    @Schema(description = "keyword")
    private String keyword;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "部门id")
    private String deptId;
}
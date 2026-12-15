package com.th.system.api.dto.query;

import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "系统用户")
public class UserQuery extends Query {

    @Schema(description = "租户编码")
    private String tenantId;

    @Schema(description = "id集合")
    private List<Long> ids;

    @Schema(description = "查询关键字")
    private String keyword;

    @Schema(description = "登录账号")
    private String account;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "账号状态 0=禁用 1=正常")
    private Integer status;

    @Schema(description = "所属部门id集合")
    private String deptId;
}

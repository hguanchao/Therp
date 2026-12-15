package com.th.system.api.vo;

import com.th.common.core.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@Schema(description = "系统用户")
public class UserVO implements Serializable {

    @Schema(description = "主键id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @Schema(description = "租户编码")
    private String tenantId;

    @Schema(description = "登录账号")
    private String account;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "头像地址")
    private String avatar;

    @Schema(description = "电子邮箱")
    private String email;

    @Schema(description = "手机号码")
    private String phone;

    @Schema(description = "出生日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date birthday;

    @Schema(description = "性别 0=未知 1=男 2=女")
    private Integer gender;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "是否超级管理员 0=否 1=是")
    private Integer isSuper;

    @Schema(description = "账号状态 0=禁用 1=正常")
    private Integer status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;

    @Schema(description = "所属部门id集合")
    private String deptId;

    @Schema(description = "任职岗位id集合")
    private String postId;

    @Schema(description = "第三方认证标识")
    private String oauthId;

    @Schema(description = "角色id")
    private String roleId;
}

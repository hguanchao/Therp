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
@Schema(description = "用户")
public class UserVO implements Serializable {

    @Schema(description = "用户id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @Schema(description = "租户id")
    private String tenantId;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "email")
    private String email;

    @Schema(description = "电话")
    private String phone;

    @Schema(description = "生日")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date birthday;

    @Schema(description = "gender")
    private Integer gender;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "超级管理员")
    private Integer isSuper;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;

    @Schema(description = "部门id")
    private String deptId;

    @Schema(description = "postid")
    private String postId;

    @Schema(description = "oauthid")
    private String oauthId;

    @Schema(description = "角色id")
    private String roleId;
}
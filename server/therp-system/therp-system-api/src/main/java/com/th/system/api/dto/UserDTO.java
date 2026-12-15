package com.th.system.api.dto;

import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 用户保存入参
 */
@Data
@Schema(description = "系统用户")
public class UserDTO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "登录账号")
    @NotBlank(message = "账号不能为空")
    private String account;

    @Schema(description = "登录密码哈希")
    @Size(min = 6, max = 32, message = "密码长度需在6到32位之间")
    private String password;

    @Schema(description = "用户昵称")
    @NotBlank(message = "昵称不能为空")
    private String nickname;

    @Schema(description = "电子邮箱")
    private String email;

    @Schema(description = "手机号码")
    private String phone;

    @Schema(description = "出生日期")
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date birthday;

    @Schema(description = "性别 0=未知 1=男 2=女")
    private Integer gender;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "账号状态 0=禁用 1=正常")
    private Integer status;

    @Schema(description = "所属部门id集合")
    private String deptId;

    @Schema(description = "任职岗位id集合")
    private String postId;

    @Schema(description = "第三方认证标识")
    private String oauthId;

    @Schema(description = "角色id")
    private String roleId;
}

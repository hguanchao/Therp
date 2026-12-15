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
@Schema(description = "用户")
public class UserDTO {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "用户账号")
    @NotBlank(message = "账号不能为空")
    private String account;

    @Schema(description = "登录密码")
    @Size(min = 6, max = 32, message = "密码长度需在6到32位之间")
    private String password;

    @Schema(description = "昵称")
    @NotBlank(message = "昵称不能为空")
    private String nickname;

    @Schema(description = "email")
    private String email;

    @Schema(description = "电话")
    private String phone;

    @Schema(description = "生日")
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date birthday;

    @Schema(description = "gender")
    private Integer gender;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "部门id")
    private String deptId;

    @Schema(description = "postid")
    private String postId;

    @Schema(description = "oauthid")
    private String oauthId;

    @Schema(description = "角色id")
    private String roleId;
}
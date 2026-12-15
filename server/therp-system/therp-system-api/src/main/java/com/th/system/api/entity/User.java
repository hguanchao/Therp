package com.th.system.api.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 系统用户
 */
@Data
@TableName(value = "sys_user")
@EqualsAndHashCode(callSuper = true)
public class User extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 租户编码
     */
    @TableField(fill = FieldFill.INSERT)
    private String tenantId;

    /**
     * 登录账号
     */
    private String account;

    /**
     * 登录密码哈希
     */
    private String password;

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 头像地址
     */
    private String avatar;

    /**
     * 电子邮箱
     */
    private String email;

    /**
     * 手机号码
     */
    private String phone;

    /**
     * 出生日期
     */
    private Date birthday;

    /**
     * 性别 0=未知 1=男 2=女
     */
    private Integer gender;

    /**
     * 地址
     */
    private String address;

    /**
     * 是否超级管理员 0=否 1=是
     */
    private Integer isSuper;

    /**
     * 账号状态 0=禁用 1=正常
     */
    private Integer status;

    /**
     * 所属部门id集合
     */
    private String deptId;

    /**
     * 任职岗位id集合
     */
    private String postId;

    /**
     * 第三方认证标识
     */
    private String oauthId;
}

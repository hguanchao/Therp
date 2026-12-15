package com.th.system.api.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 角色自定义数据范围与部门关联
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_role_dept")
public class RoleDept {

    /**
     * 角色id
     */
    private Long roleId;

    /**
     * 授权部门id
     */
    private Long deptId;
}

package com.th.erp.api.platform.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 组织节点查询对象。
 *
 * <p>写入统一走系统模块 IDeptService.save；ERP 只查询 sys_dept 时使用本 VO 接收。
 */
@Data
public class OrgDeptVO implements Serializable {

    private Long id;

    private Long parentId;

    private String ancestors;

    private String code;

    private String name;

    private Integer status;
}

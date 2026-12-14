package com.th.erp.biz.platform.service;

import com.th.erp.api.platform.vo.OrgDeptVO;

import java.util.Collection;
import java.util.List;

/**
 * ERP 组织节点查询服务。
 *
 * <p>组织节点的新增、修改、删除统一由系统模块 IDeptService 负责；ERP 只做查询扩展。
 */
public interface IOrgDeptService {

    List<OrgDeptVO> listByIds(Collection<Long> ids);

    OrgDeptVO getById(Long id);

    List<OrgDeptVO> listAll();
}

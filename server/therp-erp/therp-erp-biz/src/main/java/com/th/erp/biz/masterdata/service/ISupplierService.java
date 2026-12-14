package com.th.erp.biz.masterdata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import com.th.erp.api.masterdata.dto.SupplierDTO;
import com.th.erp.api.masterdata.dto.query.SupplierQuery;
import com.th.erp.api.masterdata.entity.Supplier;
import com.th.erp.api.masterdata.vo.SupplierVO;

import java.util.List;

/**
 * 供应商管理服务
 */
public interface ISupplierService extends IService<Supplier> {

    /**
     * 供应商分页列表
     *
     * @param body 查询条件
     * @return 分页列表
     */
    IPage<SupplierVO> pageList(SupplierQuery body);

    /**
     * 保存供应商
     *
     * @param body 表单数据
     * @return 是否成功
     */
    boolean save(SupplierDTO body);

    /**
     * 删除供应商
     *
     * @param ids 数据id，支持批量
     * @return 是否成功
     */
    boolean deleted(List<Long> ids);
}

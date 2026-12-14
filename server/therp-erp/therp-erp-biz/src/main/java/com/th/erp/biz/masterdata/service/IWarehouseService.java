package com.th.erp.biz.masterdata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import com.th.erp.api.masterdata.dto.WarehouseDTO;
import com.th.erp.api.masterdata.dto.query.WarehouseQuery;
import com.th.erp.api.masterdata.entity.Warehouse;
import com.th.erp.api.masterdata.vo.WarehouseVO;

import java.util.List;

/**
 * 仓库管理服务
 */
public interface IWarehouseService extends IService<Warehouse> {

    /**
     * 仓库分页列表
     *
     * @param body 查询条件
     * @return 分页列表
     */
    IPage<WarehouseVO> pageList(WarehouseQuery body);

    /**
     * 保存仓库
     *
     * @param body 表单数据
     * @return 是否成功
     */
    boolean save(WarehouseDTO body);

    /**
     * 删除仓库
     *
     * @param ids 数据id，支持批量
     * @return 是否成功
     */
    boolean deleted(List<Long> ids);
}

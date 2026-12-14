package com.th.erp.biz.masterdata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import com.th.erp.api.masterdata.dto.StoreDTO;
import com.th.erp.api.masterdata.dto.query.StoreQuery;
import com.th.erp.api.masterdata.entity.Store;
import com.th.erp.api.masterdata.vo.StoreVO;

import java.util.List;

/**
 * 门店管理服务
 */
public interface IStoreService extends IService<Store> {

    /**
     * 门店分页列表
     *
     * @param body 查询条件
     * @return 分页列表
     */
    IPage<StoreVO> pageList(StoreQuery body);

    /**
     * 保存门店
     *
     * @param body 表单数据
     * @return 是否成功
     */
    boolean save(StoreDTO body);

    /**
     * 删除门店
     *
     * @param ids 数据id，支持批量
     * @return 是否成功
     */
    boolean deleted(List<Long> ids);
}

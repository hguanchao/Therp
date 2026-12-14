package com.th.erp.biz.masterdata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import com.th.erp.api.masterdata.dto.StoreProductDTO;
import com.th.erp.api.masterdata.dto.query.StoreProductQuery;
import com.th.erp.api.masterdata.entity.StoreProduct;
import com.th.erp.api.masterdata.vo.StoreProductVO;

import java.util.List;

/**
 * 门店商品管理服务
 */
public interface IStoreProductService extends IService<StoreProduct> {

    /**
     * 门店商品分页列表
     *
     * @param body 查询条件
     * @return 分页列表
     */
    IPage<StoreProductVO> pageList(StoreProductQuery body);

    /**
     * 保存门店商品
     *
     * @param body 表单数据
     * @return 是否成功
     */
    boolean save(StoreProductDTO body);

    /**
     * 删除门店商品
     *
     * @param ids 数据id，支持批量
     * @return 是否成功
     */
    boolean deleted(List<Long> ids);
}

package com.th.erp.biz.masterdata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import com.th.erp.api.masterdata.dto.ProductDTO;
import com.th.erp.api.masterdata.dto.query.ProductQuery;
import com.th.erp.api.masterdata.entity.Product;
import com.th.erp.api.masterdata.vo.ProductVO;

import java.util.List;

/**
 * 商品管理服务
 */
public interface IProductService extends IService<Product> {

    /**
     * 商品分页列表
     *
     * @param body 查询条件
     * @return 分页列表
     */
    IPage<ProductVO> pageList(ProductQuery body);

    /**
     * 保存商品
     *
     * @param body 表单数据
     * @return 是否成功
     */
    boolean save(ProductDTO body);

    /**
     * 删除商品
     *
     * @param ids 数据id，支持批量
     * @return 是否成功
     */
    boolean deleted(List<Long> ids);
}

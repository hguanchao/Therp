package com.th.erp.biz.masterdata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import com.th.erp.api.masterdata.dto.ProductBarcodeDTO;
import com.th.erp.api.masterdata.dto.query.ProductBarcodeQuery;
import com.th.erp.api.masterdata.entity.ProductBarcode;
import com.th.erp.api.masterdata.vo.ProductBarcodeVO;

import java.util.List;

/**
 * 商品条码管理服务
 */
public interface IProductBarcodeService extends IService<ProductBarcode> {

    /**
     * 商品条码分页列表
     *
     * @param body 查询条件
     * @return 分页列表
     */
    IPage<ProductBarcodeVO> pageList(ProductBarcodeQuery body);

    /**
     * 保存商品条码
     *
     * @param body 表单数据
     * @return 是否成功
     */
    boolean save(ProductBarcodeDTO body);

    /**
     * 删除商品条码
     *
     * @param ids 数据id，支持批量
     * @return 是否成功
     */
    boolean deleted(List<Long> ids);
}

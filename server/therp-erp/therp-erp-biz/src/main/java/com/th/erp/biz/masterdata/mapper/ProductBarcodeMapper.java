package com.th.erp.biz.masterdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.masterdata.entity.ProductBarcode;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品条码数据访问
 */
@Mapper
public interface ProductBarcodeMapper extends BaseMapper<ProductBarcode> {
}

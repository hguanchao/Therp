package com.th.erp.biz.masterdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.masterdata.entity.StoreProduct;
import org.apache.ibatis.annotations.Mapper;

/**
 * 门店商品数据访问
 */
@Mapper
public interface StoreProductMapper extends BaseMapper<StoreProduct> {
}

package com.th.erp.biz.masterdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.masterdata.entity.Product;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品数据访问
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}

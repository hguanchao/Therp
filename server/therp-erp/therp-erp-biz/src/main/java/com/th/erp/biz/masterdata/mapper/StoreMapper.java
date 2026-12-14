package com.th.erp.biz.masterdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.masterdata.entity.Store;
import org.apache.ibatis.annotations.Mapper;

/**
 * 门店数据访问
 */
@Mapper
public interface StoreMapper extends BaseMapper<Store> {
}

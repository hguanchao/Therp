package com.th.erp.biz.masterdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.masterdata.entity.Warehouse;
import org.apache.ibatis.annotations.Mapper;

/**
 * 仓库数据访问
 */
@Mapper
public interface WarehouseMapper extends BaseMapper<Warehouse> {
}

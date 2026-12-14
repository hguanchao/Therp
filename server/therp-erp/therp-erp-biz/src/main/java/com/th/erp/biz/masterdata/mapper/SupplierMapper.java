package com.th.erp.biz.masterdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.masterdata.entity.Supplier;
import org.apache.ibatis.annotations.Mapper;

/**
 * 供应商数据访问
 */
@Mapper
public interface SupplierMapper extends BaseMapper<Supplier> {
}

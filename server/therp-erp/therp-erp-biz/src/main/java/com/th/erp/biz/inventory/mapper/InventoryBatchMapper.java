package com.th.erp.biz.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.inventory.entity.InventoryBatch;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存批次数据访问
 */
@Mapper
public interface InventoryBatchMapper extends BaseMapper<InventoryBatch> {
}

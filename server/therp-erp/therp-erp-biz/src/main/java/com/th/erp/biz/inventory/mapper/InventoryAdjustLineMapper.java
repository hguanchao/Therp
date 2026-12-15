package com.th.erp.biz.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.inventory.entity.InventoryAdjustLine;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存调整单明细数据访问
 */
@Mapper
public interface InventoryAdjustLineMapper extends BaseMapper<InventoryAdjustLine> {
}

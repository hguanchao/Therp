package com.th.erp.biz.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.erp.api.inventory.dto.query.InventoryAdjustQuery;
import com.th.erp.api.inventory.entity.InventoryAdjust;
import com.th.erp.api.inventory.vo.InventoryAdjustVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 库存调整单数据访问
 */
@Mapper
public interface InventoryAdjustMapper extends BaseMapper<InventoryAdjust> {

    InventoryAdjust selectForUpdate(@Param("id") Long id);

    IPage<InventoryAdjustVO> selectPageList(IPage<InventoryAdjustVO> page,
                                            @Param("query") InventoryAdjustQuery query);
}

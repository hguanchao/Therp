package com.th.erp.biz.replenishment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.replenishment.entity.InventoryTransfer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 调拨单数据访问
 */
@Mapper
public interface InventoryTransferMapper extends BaseMapper<InventoryTransfer> {

    InventoryTransfer selectForUpdate(@Param("id") Long id);
}

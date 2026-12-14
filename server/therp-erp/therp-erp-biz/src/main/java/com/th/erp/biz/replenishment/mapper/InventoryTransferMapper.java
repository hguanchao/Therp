package com.th.erp.biz.replenishment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.replenishment.entity.InventoryTransfer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 调拨单数据访问
 */
@Mapper
public interface InventoryTransferMapper extends BaseMapper<InventoryTransfer> {

    @Select("SELECT * FROM inv_transfer WHERE id = #{id} AND is_deleted = 0 FOR UPDATE")
    InventoryTransfer selectForUpdate(@Param("id") Long id);
}

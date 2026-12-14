package com.th.erp.biz.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.inventory.entity.InventoryTxn;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;

/**
 * 库存流水数据访问
 */
@Mapper
public interface InventoryTxnMapper extends BaseMapper<InventoryTxn> {

    @Select("""
            SELECT COUNT(1)
            FROM inv_txn
            WHERE warehouse_id = #{warehouseId}
              AND product_id = #{productId}
              AND batch_id = #{batchId}
              AND txn_type = 2
              AND biz_type <> 2
              AND create_time >= #{after}
              AND is_deleted = 0
            """)
    long countOutboundAfter(@Param("warehouseId") Long warehouseId,
                            @Param("productId") Long productId,
                            @Param("batchId") Long batchId,
                            @Param("after") Date after);
}

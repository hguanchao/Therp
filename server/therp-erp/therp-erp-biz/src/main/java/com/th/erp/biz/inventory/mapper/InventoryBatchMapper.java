package com.th.erp.biz.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.inventory.entity.InventoryBatch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import lombok.Data;

/**
 * 库存批次数据访问
 */
@Mapper
public interface InventoryBatchMapper extends BaseMapper<InventoryBatch> {

    @Data
    class BatchQuery {
        private Long warehouseId;
        private Long productId;
        private String batchNo;
    }

    InventoryBatch findOne(@Param("query") BatchQuery query);

    int insertIfAbsent(@Param("batch") InventoryBatch batch);
}

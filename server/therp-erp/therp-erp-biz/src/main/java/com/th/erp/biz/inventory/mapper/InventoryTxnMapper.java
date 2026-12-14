package com.th.erp.biz.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.inventory.entity.InventoryTxn;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import lombok.Data;

/**
 * 库存流水数据访问
 */
@Mapper
public interface InventoryTxnMapper extends BaseMapper<InventoryTxn> {

    @Data
    class TxnQuery {
        private Long warehouseId;
        private Long productId;
        private Long batchId;
        private Date after;
        private Integer bizType;
        private Long bizId;
    }

    long countOutboundAfter(@Param("query") TxnQuery query);

    List<InventoryTxn> listByBiz(@Param("query") TxnQuery query);
}

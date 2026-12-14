package com.th.erp.biz.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.inventory.entity.InventoryBalance;
import lombok.Builder;
import lombok.Data;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 库存余额数据访问
 */
@Mapper
public interface InventoryBalanceMapper extends BaseMapper<InventoryBalance> {

    @Data
    @Builder
    class BalanceDTO {
        private Long id;
        private Long companyId;
        private Long warehouseId;
        private Long productId;
        private Long batchId;
        private BigDecimal qty;
        private BigDecimal unitCost;
        private BigDecimal amount;
        private Long userId;
    }

    int increase(@Param("dto") BalanceDTO dto);

    BigDecimal decrease(@Param("dto") BalanceDTO dto);

    BigDecimal reverseIncrease(@Param("dto") BalanceDTO dto);

    long countByBatch(@Param("dto") BalanceDTO dto);

    List<InventoryBalance> listAvailable(@Param("dto") BalanceDTO dto);

    BigDecimal availableQty(@Param("warehouseId") Long warehouseId,
                            @Param("productId") Long productId);

    long countByProductId(@Param("productId") Long productId);

    long countByWarehouseId(@Param("warehouseId") Long warehouseId);
}

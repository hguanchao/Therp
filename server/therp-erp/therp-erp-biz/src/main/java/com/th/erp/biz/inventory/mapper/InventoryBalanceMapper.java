package com.th.erp.biz.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.inventory.entity.InventoryBalance;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

/**
 * 库存余额数据访问
 */
@Mapper
public interface InventoryBalanceMapper extends BaseMapper<InventoryBalance> {

    @Insert("""
            INSERT INTO inv_balance (
                id, company_id, warehouse_id, product_id, batch_id, stock_status,
                qty, locked_qty, unit_cost, amount, version,
                create_user, create_time, update_user, update_time
            ) VALUES (
                #{id}, #{companyId}, #{warehouseId}, #{productId}, #{batchId}, 1,
                #{qty}, 0, #{unitCost}, #{amount}, 0,
                #{userId}, now(), #{userId}, now()
            )
            ON CONFLICT (warehouse_id, product_id, batch_id, stock_status)
            DO UPDATE SET
                qty = inv_balance.qty + EXCLUDED.qty,
                amount = inv_balance.amount + EXCLUDED.amount,
                unit_cost = CASE
                    WHEN inv_balance.qty + EXCLUDED.qty = 0 THEN inv_balance.unit_cost
                    ELSE (inv_balance.amount + EXCLUDED.amount) / (inv_balance.qty + EXCLUDED.qty)
                END,
                version = inv_balance.version + 1,
                update_user = EXCLUDED.update_user,
                update_time = now()
            """)
    int increase(@Param("id") Long id,
                 @Param("companyId") Long companyId,
                 @Param("warehouseId") Long warehouseId,
                 @Param("productId") Long productId,
                 @Param("batchId") Long batchId,
                 @Param("qty") BigDecimal qty,
                 @Param("unitCost") BigDecimal unitCost,
                 @Param("amount") BigDecimal amount,
                 @Param("userId") Long userId);

    @Select("""
            UPDATE inv_balance
            SET qty = qty - #{qty},
                amount = amount - (#{qty} * unit_cost),
                version = version + 1,
                update_user = #{userId},
                update_time = now()
            WHERE company_id = #{companyId}
              AND warehouse_id = #{warehouseId}
              AND product_id = #{productId}
              AND batch_id = #{batchId}
              AND stock_status = 1
              AND qty >= #{qty}
              AND is_deleted = 0
            RETURNING unit_cost
            """)
    BigDecimal decrease(@Param("companyId") Long companyId,
                        @Param("warehouseId") Long warehouseId,
                        @Param("productId") Long productId,
                        @Param("batchId") Long batchId,
                        @Param("qty") BigDecimal qty,
                        @Param("userId") Long userId);

    @Select("""
            UPDATE inv_balance
            SET qty = qty - #{qty},
                amount = amount - #{amount},
                unit_cost = CASE
                    WHEN qty - #{qty} = 0 THEN unit_cost
                    ELSE (amount - #{amount}) / (qty - #{qty})
                END,
                version = version + 1,
                update_user = #{userId},
                update_time = now()
            WHERE company_id = #{companyId}
              AND warehouse_id = #{warehouseId}
              AND product_id = #{productId}
              AND batch_id = #{batchId}
              AND stock_status = 1
              AND qty >= #{qty}
              AND amount >= #{amount}
              AND is_deleted = 0
            RETURNING unit_cost
            """)
    BigDecimal reverseIncrease(@Param("companyId") Long companyId,
                               @Param("warehouseId") Long warehouseId,
                               @Param("productId") Long productId,
                               @Param("batchId") Long batchId,
                               @Param("qty") BigDecimal qty,
                               @Param("amount") BigDecimal amount,
                               @Param("userId") Long userId);
}

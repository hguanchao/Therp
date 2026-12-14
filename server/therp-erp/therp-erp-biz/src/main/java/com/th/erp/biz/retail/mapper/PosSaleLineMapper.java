package com.th.erp.biz.retail.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.retail.entity.PosSaleLine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.Date;

@Mapper
public interface PosSaleLineMapper extends BaseMapper<PosSaleLine> {

    @Select("""
            SELECT COALESCE(SUM(l.qty), 0)
              FROM pos_sale_line l
              JOIN pos_sale s ON s.id = l.sale_id
             WHERE s.original_sale_id = #{originalSaleId}
               AND s.sale_type = 2
               AND s.status <> 4
               AND s.is_deleted = 0
               AND l.product_id = #{productId}
               AND l.is_deleted = 0
            """)
    BigDecimal returnedQty(@Param("originalSaleId") Long originalSaleId,
                           @Param("productId") Long productId);

    @Select("""
            SELECT COALESCE(SUM(l.qty), 0)
              FROM pos_sale_line l
             WHERE l.sale_id = #{saleId} AND l.is_deleted = 0
            """)
    BigDecimal soldQty(@Param("saleId") Long saleId);

    @Select("""
            SELECT COALESCE(SUM(l.qty), 0)
              FROM pos_sale_line l
              JOIN pos_sale s ON s.id = l.sale_id
             WHERE s.original_sale_id = #{originalSaleId}
               AND s.sale_type = 2
               AND s.status <> 4
               AND s.is_deleted = 0
               AND l.is_deleted = 0
            """)
    BigDecimal returnedQtyByOriginal(@Param("originalSaleId") Long originalSaleId);

    @Select("""
            SELECT COALESCE(SUM(l.qty), 0)
              FROM pos_sale_line l
              JOIN pos_sale s ON s.id = l.sale_id
             WHERE s.original_sale_id = #{originalSaleId}
               AND s.sale_type = 2
               AND s.status <> 4
               AND s.is_deleted = 0
               AND l.product_id = #{productId}
               AND l.batch_id = #{batchId}
               AND l.is_deleted = 0
            """)
    BigDecimal returnedQtyByProductBatch(@Param("originalSaleId") Long originalSaleId,
                                         @Param("productId") Long productId,
                                         @Param("batchId") Long batchId);

    @Select("""
            SELECT COALESCE(SUM(CASE WHEN s.sale_type = 1 THEN l.qty ELSE -l.qty END), 0)
              FROM pos_sale_line l
              JOIN pos_sale s ON s.id = l.sale_id
             WHERE s.store_id = #{storeId}
               AND l.product_id = #{productId}
               AND s.status IN (1, 2, 3)
               AND s.sync_status = 2
               AND s.is_deleted = 0
               AND l.is_deleted = 0
               AND s.biz_date >= #{startDate}
            """)
    BigDecimal netSalesQty(@Param("storeId") Long storeId,
                           @Param("productId") Long productId,
                           @Param("startDate") Date startDate);
}

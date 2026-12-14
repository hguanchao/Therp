package com.th.erp.biz.retail.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.retail.entity.PosSale;
import com.th.erp.biz.settlement.model.SaleSummary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Date;

@Mapper
public interface PosSaleMapper extends BaseMapper<PosSale> {

    @Select("SELECT * FROM pos_sale WHERE id = #{id} AND is_deleted = 0 FOR UPDATE")
    PosSale selectForUpdate(@Param("id") Long id);

    @Select("""
            SELECT * FROM pos_sale
             WHERE store_id = #{storeId} AND client_sale_id = #{clientSaleId} AND is_deleted = 0
             LIMIT 1
            """)
    PosSale selectByClientSaleId(@Param("storeId") Long storeId,
                                 @Param("clientSaleId") String clientSaleId);

    @Select("""
            SELECT COALESCE(SUM(CASE WHEN sale_type = 1 THEN gross_amount ELSE 0 END), 0) AS gross_sales,
                   COALESCE(-SUM(CASE WHEN sale_type = 2 THEN gross_amount ELSE 0 END), 0) AS return_amount,
                   COALESCE(SUM(gross_amount), 0) AS net_sales,
                   COALESCE(SUM(tax_amount), 0) AS tax_amount,
                   COALESCE(SUM(cost_amount), 0) AS cost_amount
              FROM pos_sale
             WHERE store_id = #{storeId}
               AND biz_date = #{bizDate}
               AND status IN (1, 2, 3)
               AND sync_status = 2
               AND is_deleted = 0
            """)
    SaleSummary summary(@Param("storeId") Long storeId, @Param("bizDate") Date bizDate);

    @Select("""
            SELECT COUNT(*) FROM pos_sale
             WHERE store_id = #{storeId}
               AND biz_date = #{bizDate}
               AND sync_status <> 2
               AND is_deleted = 0
            """)
    long countUnsynced(@Param("storeId") Long storeId, @Param("bizDate") Date bizDate);

    @Select("""
            SELECT COUNT(*) FROM pos_sale
             WHERE store_id = #{storeId}
               AND biz_date = #{bizDate}
               AND daily_id IS NOT NULL
               AND daily_id <> #{dailyId}
               AND is_deleted = 0
            """)
    long countSettledByOther(@Param("storeId") Long storeId,
                             @Param("bizDate") Date bizDate,
                             @Param("dailyId") Long dailyId);

    @Update("""
            UPDATE pos_sale
               SET daily_id = #{dailyId}, update_time = now()
             WHERE store_id = #{storeId}
               AND biz_date = #{bizDate}
               AND status IN (1, 2, 3)
               AND daily_id IS NULL
               AND is_deleted = 0
            """)
    int bindDaily(@Param("storeId") Long storeId,
                  @Param("bizDate") Date bizDate,
                  @Param("dailyId") Long dailyId);

    @Update("""
            UPDATE pos_sale
               SET daily_id = NULL, update_time = now()
             WHERE daily_id = #{dailyId} AND is_deleted = 0
            """)
    int unbindDaily(@Param("dailyId") Long dailyId);
}

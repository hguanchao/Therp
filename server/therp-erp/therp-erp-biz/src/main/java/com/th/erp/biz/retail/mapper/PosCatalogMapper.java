package com.th.erp.biz.retail.mapper;

import com.th.erp.api.retail.vo.PosProductVO;
import com.th.erp.api.retail.vo.PosStockVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * POS 商品与库存只读查询
 */
@Mapper
public interface PosCatalogMapper {

    @Select("""
            SELECT sp.product_id,
                   p.code,
                   p.name,
                   p.spec,
                   p.unit,
                   p.tax_rate,
                   p.batch_managed,
                   sp.retail_price,
                   (SELECT b.barcode
                      FROM md_product_barcode b
                     WHERE b.product_id = p.id AND b.status = 1 AND b.is_deleted = 0
                     ORDER BY b.id
                     LIMIT 1) AS barcode,
                   COALESCE((SELECT SUM(bal.qty)
                               FROM inv_balance bal
                              WHERE bal.warehouse_id = #{warehouseId}
                                AND bal.product_id = p.id
                                AND bal.stock_status = 1
                                AND bal.qty > 0
                                AND bal.is_deleted = 0), 0) AS stock_qty
              FROM md_store_product sp
              JOIN md_product p ON p.id = sp.product_id
             WHERE sp.store_id = #{storeId}
               AND sp.status = 1
               AND sp.is_deleted = 0
               AND p.status = 1
               AND p.is_deleted = 0
               AND sp.effective_start <= now()
               AND (sp.effective_end IS NULL OR sp.effective_end > now())
               AND (COALESCE(CAST(#{keyword} AS text), '') = ''
                    OR p.code ILIKE '%' || #{keyword} || '%'
                    OR p.name ILIKE '%' || #{keyword} || '%'
                    OR EXISTS (SELECT 1 FROM md_product_barcode b
                                WHERE b.product_id = p.id AND b.status = 1 AND b.is_deleted = 0
                                  AND b.barcode ILIKE '%' || #{keyword} || '%'))
               AND (COALESCE(CAST(#{barcode} AS text), '') = ''
                    OR EXISTS (SELECT 1 FROM md_product_barcode b
                                WHERE b.product_id = p.id AND b.status = 1 AND b.is_deleted = 0
                                  AND b.barcode = #{barcode}))
             ORDER BY p.code
             LIMIT 200
            """)
    List<PosProductVO> listProducts(@Param("storeId") Long storeId,
                                    @Param("warehouseId") Long warehouseId,
                                    @Param("keyword") String keyword,
                                    @Param("barcode") String barcode);

    @Select("""
            SELECT bal.product_id,
                   p.code AS product_code,
                   p.name AS product_name,
                   p.unit,
                   p.expiry_warn_days,
                   bal.batch_id,
                   b.batch_no,
                   b.production_date,
                   b.expiry_date,
                   bal.qty,
                   bal.unit_cost
              FROM inv_balance bal
              JOIN md_product p ON p.id = bal.product_id
              LEFT JOIN inv_batch b ON b.id = bal.batch_id
             WHERE bal.warehouse_id = #{warehouseId}
               AND bal.stock_status = 1
               AND bal.qty > 0
               AND bal.is_deleted = 0
               AND (CAST(#{productId} AS bigint) IS NULL OR bal.product_id = #{productId})
               AND (COALESCE(CAST(#{keyword} AS text), '') = ''
                    OR p.code ILIKE '%' || #{keyword} || '%'
                    OR p.name ILIKE '%' || #{keyword} || '%')
             ORDER BY p.code, b.expiry_date NULLS LAST, bal.batch_id
            """)
    List<PosStockVO> listStock(@Param("warehouseId") Long warehouseId,
                               @Param("productId") Long productId,
                               @Param("keyword") String keyword);
}

package com.th.erp.biz.replenishment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.erp.api.replenishment.entity.InventoryTransferLine;
import com.th.erp.api.replenishment.vo.InTransitVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

/**
 * 调拨明细数据访问
 */
@Mapper
public interface InventoryTransferLineMapper extends BaseMapper<InventoryTransferLine> {

    @Delete("DELETE FROM inv_transfer_line WHERE transfer_id = #{transferId}")
    int deleteByTransferId(@Param("transferId") Long transferId);

    @Select("""
            SELECT COALESCE(SUM(l.qty - l.received_qty), 0)
            FROM inv_transfer_line l
            JOIN inv_transfer t ON t.id = l.transfer_id
            WHERE t.to_store_id = #{storeId}
              AND l.product_id = #{productId}
              AND t.status IN (2, 3)
              AND t.is_deleted = 0
              AND l.is_deleted = 0
            """)
    BigDecimal inTransitQty(@Param("storeId") Long storeId, @Param("productId") Long productId);

    @Select("""
            <script>
            SELECT t.to_store_id,
                   l.product_id,
                   p.code AS product_code,
                   p.name AS product_name,
                   t.id AS transfer_id,
                   t.transfer_no,
                   t.request_id,
                   SUM(l.qty) AS shipped_qty,
                   SUM(l.received_qty) AS received_qty,
                   SUM(l.qty - l.received_qty) AS in_transit_qty
            FROM inv_transfer_line l
            JOIN inv_transfer t ON t.id = l.transfer_id
            JOIN md_product p ON p.id = l.product_id
            WHERE t.status IN (2, 3)
              AND t.is_deleted = 0
              AND l.is_deleted = 0
            <if test="storeId != null"> AND t.to_store_id = #{storeId}</if>
            <if test="requestId != null"> AND t.request_id = #{requestId}</if>
            <if test="productId != null"> AND l.product_id = #{productId}</if>
            GROUP BY t.to_store_id, l.product_id, p.code, p.name, t.id, t.transfer_no, t.request_id
            ORDER BY t.id DESC
            </script>
            """)
    IPage<InTransitVO> pageInTransit(IPage<InTransitVO> page,
                                     @Param("storeId") Long storeId,
                                     @Param("requestId") Long requestId,
                                     @Param("productId") Long productId);
}

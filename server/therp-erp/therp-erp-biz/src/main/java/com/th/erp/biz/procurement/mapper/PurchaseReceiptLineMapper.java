package com.th.erp.biz.procurement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.procurement.entity.PurchaseReceiptLine;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 采购收货明细数据访问
 */
@Mapper
public interface PurchaseReceiptLineMapper extends BaseMapper<PurchaseReceiptLine> {

    @Delete("DELETE FROM pur_receipt_line WHERE receipt_id = #{receiptId}")
    int deleteByReceiptId(@Param("receiptId") Long receiptId);
}

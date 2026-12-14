package com.th.erp.biz.replenishment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.replenishment.entity.StoreReceiptLine;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 门店收货明细数据访问
 */
@Mapper
public interface StoreReceiptLineMapper extends BaseMapper<StoreReceiptLine> {

    @Delete("DELETE FROM rpl_receipt_line WHERE receipt_id = #{receiptId}")
    int deleteByReceiptId(@Param("receiptId") Long receiptId);
}

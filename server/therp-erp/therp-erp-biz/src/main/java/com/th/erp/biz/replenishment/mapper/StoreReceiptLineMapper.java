package com.th.erp.biz.replenishment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.replenishment.entity.StoreReceiptLine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 门店收货明细数据访问
 */
@Mapper
public interface StoreReceiptLineMapper extends BaseMapper<StoreReceiptLine> {

    int deleteByReceiptId(@Param("receiptId") Long receiptId);

    List<StoreReceiptLine> listByReceiptId(@Param("receiptId") Long receiptId);
}

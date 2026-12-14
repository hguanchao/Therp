package com.th.erp.biz.replenishment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.replenishment.entity.StoreReceipt;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 门店收货单数据访问
 */
@Mapper
public interface StoreReceiptMapper extends BaseMapper<StoreReceipt> {

    StoreReceipt selectForUpdate(@Param("id") Long id);
}

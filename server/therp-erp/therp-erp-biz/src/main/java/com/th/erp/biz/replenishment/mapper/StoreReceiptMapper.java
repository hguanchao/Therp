package com.th.erp.biz.replenishment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.replenishment.entity.StoreReceipt;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 门店收货单数据访问
 */
@Mapper
public interface StoreReceiptMapper extends BaseMapper<StoreReceipt> {

    @Select("SELECT * FROM rpl_receipt WHERE id = #{id} AND is_deleted = 0 FOR UPDATE")
    StoreReceipt selectForUpdate(@Param("id") Long id);
}

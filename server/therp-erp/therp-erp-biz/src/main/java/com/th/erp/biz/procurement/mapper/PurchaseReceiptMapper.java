package com.th.erp.biz.procurement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.procurement.entity.PurchaseReceipt;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 采购收货单数据访问
 */
@Mapper
public interface PurchaseReceiptMapper extends BaseMapper<PurchaseReceipt> {

    @Select("SELECT * FROM pur_receipt WHERE id = #{id} AND is_deleted = 0 FOR UPDATE")
    PurchaseReceipt selectForUpdate(@Param("id") Long id);
}

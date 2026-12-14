package com.th.erp.biz.procurement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.procurement.entity.PurchaseOrderLine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 采购订单明细数据访问
 */
@Mapper
public interface PurchaseOrderLineMapper extends BaseMapper<PurchaseOrderLine> {

    int deleteByOrderId(@Param("orderId") Long orderId);

    List<PurchaseOrderLine> listByOrderId(@Param("orderId") Long orderId);
}

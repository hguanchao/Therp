package com.th.erp.biz.procurement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.erp.api.procurement.dto.query.PurchaseOrderQuery;
import com.th.erp.api.procurement.entity.PurchaseOrder;
import com.th.erp.api.procurement.vo.PurchaseOrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 采购订单数据访问
 */
@Mapper
public interface PurchaseOrderMapper extends BaseMapper<PurchaseOrder> {

    PurchaseOrder selectForUpdate(@Param("id") Long id);

    IPage<PurchaseOrderVO> selectPageList(IPage<PurchaseOrderVO> page,
                                          @Param("query") PurchaseOrderQuery query);
}

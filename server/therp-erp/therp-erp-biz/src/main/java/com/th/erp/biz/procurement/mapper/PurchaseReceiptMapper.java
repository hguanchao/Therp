package com.th.erp.biz.procurement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.erp.api.procurement.dto.query.PurchaseReceiptQuery;
import com.th.erp.api.procurement.entity.PurchaseReceipt;
import com.th.erp.api.procurement.vo.PurchaseReceiptVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 采购收货单数据访问
 */
@Mapper
public interface PurchaseReceiptMapper extends BaseMapper<PurchaseReceipt> {

    PurchaseReceipt selectForUpdate(@Param("id") Long id);

    IPage<PurchaseReceiptVO> selectPageList(IPage<PurchaseReceiptVO> page,
                                            @Param("query") PurchaseReceiptQuery query);
}

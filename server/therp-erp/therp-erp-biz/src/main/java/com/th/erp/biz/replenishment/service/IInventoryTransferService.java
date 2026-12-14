package com.th.erp.biz.replenishment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import com.th.erp.api.replenishment.dto.query.InTransitQuery;
import com.th.erp.api.replenishment.dto.query.InventoryTransferQuery;
import com.th.erp.api.replenishment.entity.InventoryTransfer;
import com.th.erp.api.replenishment.vo.InTransitVO;
import com.th.erp.api.replenishment.vo.InventoryTransferVO;

public interface IInventoryTransferService extends IService<InventoryTransfer> {

    IPage<InventoryTransferVO> pageList(InventoryTransferQuery query);

    InventoryTransferVO detail(Long id);

    IPage<InTransitVO> pageInTransit(InTransitQuery query);
}

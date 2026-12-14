package com.th.erp.biz.replenishment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import com.th.erp.api.replenishment.dto.ReplenishmentApproveDTO;
import com.th.erp.api.replenishment.dto.ReplenishmentRequestDTO;
import com.th.erp.api.replenishment.dto.ReplenishmentShipDTO;
import com.th.erp.api.replenishment.dto.query.ReplenishmentRequestQuery;
import com.th.erp.api.replenishment.entity.ReplenishmentRequest;
import com.th.erp.api.replenishment.vo.InventoryTransferVO;
import com.th.erp.api.replenishment.vo.ReplenishmentRequestVO;

public interface IReplenishmentRequestService extends IService<ReplenishmentRequest> {

    IPage<ReplenishmentRequestVO> pageList(ReplenishmentRequestQuery query);

    ReplenishmentRequestVO detail(Long id);

    ReplenishmentRequestVO save(ReplenishmentRequestDTO body);

    ReplenishmentRequestVO submit(Long id);

    ReplenishmentRequestVO approve(Long id, ReplenishmentApproveDTO body);

    InventoryTransferVO ship(Long id, ReplenishmentShipDTO body);
}

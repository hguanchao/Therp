package com.th.erp.biz.inventory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.erp.api.inventory.dto.InventoryAdjustDTO;
import com.th.erp.api.inventory.dto.query.InventoryAdjustQuery;
import com.th.erp.api.inventory.vo.InventoryAdjustVO;
import com.th.erp.api.inventory.vo.InventoryStockVO;

import java.util.List;

/**
 * 库存调整服务接口
 */
public interface IInventoryAdjustService {

    IPage<InventoryAdjustVO> pageList(InventoryAdjustQuery query);

    InventoryAdjustVO detail(Long id);

    InventoryAdjustVO save(InventoryAdjustDTO body);

    InventoryAdjustVO post(Long id);

    InventoryAdjustVO cancel(Long id);

    List<InventoryStockVO> stock(Long warehouseId, List<Long> productIds);
}

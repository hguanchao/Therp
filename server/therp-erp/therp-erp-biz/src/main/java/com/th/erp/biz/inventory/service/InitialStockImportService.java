package com.th.erp.biz.inventory.service;

import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.DateUtil;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.inventory.dto.InitialStockDTO;
import com.th.erp.biz.masterdata.service.ICompanyService;
import com.th.erp.biz.platform.service.DataScopeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 期初库存导入：按批次建立库存余额并写入期初库存流水。
 */
@Service
@RequiredArgsConstructor
public class InitialStockImportService {

    private final InventoryService inventoryService;
    private final DataScopeService dataScopeService;
    private final ICompanyService companyService;

    @Transactional(rollbackFor = Exception.class)
    public Long importStock(InitialStockDTO row) {
        if (companyService.getById(row.getCompanyId()) == null) {
            throw new ServiceException("公司不存在");
        }
        dataScopeService.requireCompany(row.getCompanyId());
        if (row.getQty().signum() <= 0) {
            throw new ServiceException("期初数量必须大于0");
        }
        var batch = inventoryService.getOrCreateBatch(row.getCompanyId(), row.getWarehouseId(),
                row.getProductId(), row.getBatchNo(), row.getProductionDate(), row.getExpiryDate());
        Long batchId = batch == null ? 0L : batch.getId();
        BigDecimal amount = row.getQty().multiply(row.getUnitCost());
        return inventoryService.increase(row.getCompanyId(), row.getWarehouseId(), row.getProductId(),
                batchId, row.getQty(), row.getUnitCost(), amount,
                ErpStatus.InventoryBizType.INITIAL_STOCK, null, null, DateUtil.now());
    }
}

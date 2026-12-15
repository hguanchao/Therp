package com.th.erp.biz.retail.service;

import com.th.erp.api.retail.dto.PosSaleDTO;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.retail.entity.PosSale;
import com.th.erp.api.retail.vo.PosSalePostVO;
import com.th.erp.api.retail.vo.PosSaleSyncResultVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * POS 离线销售批量同步
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PosSaleSyncService {

    private final IPosSaleService saleService;

    public PosSaleSyncResultVO sync(List<PosSaleDTO> sales) {
        PosSaleSyncResultVO result = new PosSaleSyncResultVO();
        for (PosSaleDTO sale : sales) {
            PosSaleSyncResultVO.Item item = new PosSaleSyncResultVO.Item();
            item.setClientSaleId(sale.getClientSaleId());
            PosSale existing = saleService.findByClientSaleId(sale.getStoreId(), sale.getClientSaleId());
            if (existing != null) {
                if (Integer.valueOf(ErpStatus.SyncStatus.CONFLICT)
                        .equals(existing.getSyncStatus())) {
                    item.setSaleId(existing.getId());
                    item.setSaleNo(existing.getSaleNo());
                    item.setSuccess(false);
                    item.setMessage("该离线销售存在库存冲突，请先处理冲突后重试");
                    result.getItems().add(item);
                    result.setFailedCount(result.getFailedCount() + 1);
                    continue;
                }
                item.setSaleId(existing.getId());
                item.setSaleNo(existing.getSaleNo());
                item.setSuccess(true);
                item.setMessage("已同步");
                result.getItems().add(item);
                result.setSuccessCount(result.getSuccessCount() + 1);
                continue;
            }
            try {
                PosSalePostVO posted = saleService.createSale(sale, true);
                item.setSaleId(posted.getSaleId());
                item.setSaleNo(posted.getSaleNo());
                item.setSuccess(true);
                item.setMessage("同步成功");
                result.setSuccessCount(result.getSuccessCount() + 1);
            } catch (Exception e) {
                item.setSuccess(false);
                item.setMessage(e.getMessage());
                result.setFailedCount(result.getFailedCount() + 1);
                try {
                    saleService.recordConflict(sale);
                    PosSale conflict = saleService.findByClientSaleId(sale.getStoreId(), sale.getClientSaleId());
                    if (conflict != null) {
                        item.setSaleId(conflict.getId());
                        item.setSaleNo(conflict.getSaleNo());
                    }
                } catch (Exception recordError) {
                    log.error("Failed to record POS sync conflict, clientSaleId={}",
                            sale.getClientSaleId(), recordError);
                }
            }
            result.getItems().add(item);
        }
        return result;
    }
}

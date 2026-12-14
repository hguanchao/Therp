package com.th.erp.biz.inventory.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.DateUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.security.utils.AuthUtil;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.inventory.entity.InventoryBalance;
import com.th.erp.api.inventory.entity.InventoryBatch;
import com.th.erp.api.inventory.entity.InventoryTxn;
import com.th.erp.api.masterdata.entity.Product;
import com.th.erp.biz.common.util.ErpAmountUtil;
import com.th.erp.biz.inventory.mapper.InventoryBalanceMapper;
import com.th.erp.biz.inventory.mapper.InventoryBatchMapper;
import com.th.erp.biz.inventory.mapper.InventoryTxnMapper;
import com.th.erp.biz.masterdata.service.IProductService;
import com.th.erp.biz.platform.service.SequenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * ERP 库存核心服务
 */
@Service
@RequiredArgsConstructor
public class InventoryService {

    public record DecreaseResult(Long txnId, BigDecimal unitCost, BigDecimal amount) {
    }

    private final InventoryBatchMapper batchMapper;
    private final InventoryBalanceMapper balanceMapper;
    private final InventoryTxnMapper txnMapper;
    private final IProductService productService;
    private final SequenceService sequenceService;

    @Transactional(rollbackFor = Exception.class)
    public InventoryBatch getOrCreateBatch(Long companyId, Long warehouseId, Long productId,
                                           String batchNo, Date productionDate, Date expiryDate) {
        Product product = productService.getById(productId);
        if (product == null) {
            throw new ServiceException("商品不存在");
        }
        if (ObjUtil.isEmpty(product.getBatchManaged()) || product.getBatchManaged() == 0) {
            return null;
        }
        if (batchNo == null || batchNo.isBlank()) {
            throw new ServiceException("批次商品必须录入批号");
        }
        if (productionDate == null || expiryDate == null) {
            throw new ServiceException("批次商品必须录入生产日期和到期日期");
        }
        if (expiryDate.before(productionDate)) {
            throw new ServiceException("到期日期不得早于生产日期");
        }
        InventoryBatch existing = batchMapper.selectOne(Wrappers.<InventoryBatch>lambdaQuery()
                .eq(InventoryBatch::getWarehouseId, warehouseId)
                .eq(InventoryBatch::getProductId, productId)
                .eq(InventoryBatch::getBatchNo, batchNo)
                .last("LIMIT 1"));
        if (existing != null) {
            return existing;
        }
        InventoryBatch batch = new InventoryBatch();
        batch.setCompanyId(companyId);
        batch.setWarehouseId(warehouseId);
        batch.setProductId(productId);
        batch.setBatchNo(batchNo);
        batch.setProductionDate(productionDate);
        batch.setExpiryDate(expiryDate);
        batch.setStatus(1);
        try {
            batchMapper.insert(batch);
            return batch;
        } catch (DuplicateKeyException e) {
            return batchMapper.selectOne(Wrappers.<InventoryBatch>lambdaQuery()
                    .eq(InventoryBatch::getWarehouseId, warehouseId)
                    .eq(InventoryBatch::getProductId, productId)
                    .eq(InventoryBatch::getBatchNo, batchNo)
                    .last("LIMIT 1"));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public Long increase(Long companyId, Long warehouseId, Long productId, Long batchId,
                         BigDecimal qty, BigDecimal unitCost, BigDecimal amount,
                         Integer bizType, Long bizId, Long bizLineId, Date occurredAt) {
        Long userId = AuthUtil.getUserId();
        balanceMapper.increase(IdWorker.getId(), companyId, warehouseId, productId,
                batchId == null ? 0L : batchId, qty, ErpAmountUtil.nvl(unitCost),
                ErpAmountUtil.nvl(amount), userId);
        return writeTxn(companyId, ErpStatus.InventoryTxnType.IN, bizType, bizId, bizLineId,
                warehouseId, productId, batchId == null ? 0L : batchId, qty, unitCost, amount, occurredAt);
    }

    @Transactional(rollbackFor = Exception.class)
    public DecreaseResult decrease(Long companyId, Long warehouseId, Long productId, Long batchId,
                                   BigDecimal qty, Integer bizType, Long bizId, Long bizLineId, Date occurredAt) {
        Long userId = AuthUtil.getUserId();
        BigDecimal unitCost = balanceMapper.decrease(companyId, warehouseId, productId,
                batchId == null ? 0L : batchId, qty, userId);
        if (unitCost == null) {
            Long count = balanceMapper.selectCount(Wrappers.<InventoryBalance>lambdaQuery()
                    .eq(InventoryBalance::getWarehouseId, warehouseId)
                    .eq(InventoryBalance::getProductId, productId)
                    .eq(InventoryBalance::getBatchId, batchId == null ? 0L : batchId)
                    .eq(InventoryBalance::getStockStatus, 1));
            throw new ServiceException(count == 0 ? "库存记录不存在" : "库存不足");
        }
        BigDecimal amount = ErpAmountUtil.amount(qty, unitCost);
        Long txnId = writeTxn(companyId, ErpStatus.InventoryTxnType.OUT, bizType, bizId, bizLineId,
                warehouseId, productId, batchId == null ? 0L : batchId, qty.negate(), unitCost,
                amount.negate(), occurredAt);
        return new DecreaseResult(txnId, unitCost, amount);
    }

    @Transactional(rollbackFor = Exception.class)
    public void reverseIncrease(Long companyId, Long warehouseId, Long productId, Long batchId,
                                BigDecimal qty, BigDecimal amount, Long bizId, Long bizLineId,
                                Date occurredAt) {
        Long userId = AuthUtil.getUserId();
        BigDecimal unitCost = balanceMapper.reverseIncrease(companyId, warehouseId, productId,
                batchId == null ? 0L : batchId, qty, amount, userId);
        if (unitCost == null) {
            throw new ServiceException("库存已被使用或数量不足，不能红冲");
        }
        writeTxn(companyId, ErpStatus.InventoryTxnType.OUT, ErpStatus.InventoryBizType.PURCHASE_RECEIPT_REVERSE,
                bizId, bizLineId, warehouseId, productId, batchId == null ? 0L : batchId,
                qty.negate(), unitCost, amount.negate(), occurredAt);
    }

    public InventoryBatch findBatch(Long warehouseId, Long productId, String batchNo) {
        if (ObjUtil.isEmpty(batchNo)) {
            return null;
        }
        return batchMapper.selectOne(Wrappers.<InventoryBatch>lambdaQuery()
                .eq(InventoryBatch::getWarehouseId, warehouseId)
                .eq(InventoryBatch::getProductId, productId)
                .eq(InventoryBatch::getBatchNo, batchNo)
                .last("LIMIT 1"));
    }

    public InventoryBatch getBatch(Long batchId) {
        return batchId == null || batchId <= 0 ? null : batchMapper.selectById(batchId);
    }

    public boolean hasOutboundAfter(Long warehouseId, Long productId, Long batchId, Date after) {
        return txnMapper.countOutboundAfter(warehouseId, productId,
                batchId == null ? 0L : batchId, after) > 0;
    }

    public List<InventoryBalance> listBalance(Long companyId, Long warehouseId, Long productId) {
        return balanceMapper.selectList(Wrappers.<InventoryBalance>lambdaQuery()
                .eq(InventoryBalance::getCompanyId, companyId)
                .eq(ObjUtil.isNotEmpty(warehouseId), InventoryBalance::getWarehouseId, warehouseId)
                .eq(ObjUtil.isNotEmpty(productId), InventoryBalance::getProductId, productId)
                .eq(InventoryBalance::getStockStatus, 1)
                .gt(InventoryBalance::getQty, BigDecimal.ZERO)
                .orderByAsc(InventoryBalance::getBatchId));
    }

    public List<Long> listTxnIds(Integer bizType, Long bizId) {
        return txnMapper.selectList(Wrappers.<InventoryTxn>lambdaQuery()
                        .eq(InventoryTxn::getBizType, bizType)
                        .eq(InventoryTxn::getBizId, bizId)
                        .orderByAsc(InventoryTxn::getId))
                .stream()
                .map(InventoryTxn::getId)
                .toList();
    }

    public BigDecimal availableQty(Long warehouseId, Long productId) {
        return balanceMapper.selectList(Wrappers.<InventoryBalance>lambdaQuery()
                        .eq(InventoryBalance::getWarehouseId, warehouseId)
                        .eq(InventoryBalance::getProductId, productId)
                        .eq(InventoryBalance::getStockStatus, 1))
                .stream()
                .map(InventoryBalance::getQty)
                .map(ErpAmountUtil::nvl)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Long writeTxn(Long companyId, Integer txnType, Integer bizType, Long bizId, Long bizLineId,
                          Long warehouseId, Long productId, Long batchId, BigDecimal qty,
                          BigDecimal unitCost, BigDecimal amount, Date occurredAt) {
        String txnNo = sequenceService.nextNo(companyId, ErpStatus.SequenceType.INVENTORY_TXN,
                "IT", DateUtil.format(occurredAt == null ? new Date() : occurredAt, DateUtil.PURE_DATE_PATTERN));
        InventoryTxn txn = new InventoryTxn();
        txn.setCompanyId(companyId);
        txn.setTxnNo(txnNo);
        txn.setTxnType(txnType);
        txn.setBizType(bizType);
        txn.setBizId(bizId);
        txn.setBizLineId(bizLineId);
        txn.setWarehouseId(warehouseId);
        txn.setProductId(productId);
        txn.setBatchId(batchId);
        txn.setQty(qty);
        txn.setUnitCost(ErpAmountUtil.nvl(unitCost));
        txn.setAmount(ErpAmountUtil.nvl(amount));
        txn.setOccurredAt(occurredAt == null ? new Date() : occurredAt);
        txnMapper.insert(txn);
        return txn.getId();
    }
}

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
import com.th.erp.api.masterdata.entity.Warehouse;
import com.th.erp.biz.common.util.AmountUtil;
import com.th.erp.biz.inventory.mapper.InventoryBalanceMapper;
import com.th.erp.biz.inventory.mapper.InventoryBatchMapper;
import com.th.erp.biz.inventory.mapper.InventoryTxnMapper;
import com.th.erp.biz.masterdata.service.IProductService;
import com.th.erp.biz.masterdata.service.IWarehouseService;
import com.th.erp.biz.platform.service.SequenceService;
import lombok.RequiredArgsConstructor;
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
    private final IWarehouseService warehouseService;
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
        InventoryBatch existing = batchMapper.findOne(batchQuery(warehouseId, productId, batchNo));
        if (existing != null) {
            return existing;
        }
        InventoryBatch batch = new InventoryBatch();
        batch.setId(IdWorker.getId());
        batch.setCompanyId(companyId);
        batch.setWarehouseId(warehouseId);
        batch.setProductId(productId);
        batch.setBatchNo(batchNo);
        batch.setProductionDate(productionDate);
        batch.setExpiryDate(expiryDate);
        batch.setStatus(1);
        batch.setCreateUser(AuthUtil.getUserId());
        batch.setUpdateUser(AuthUtil.getUserId());
        batchMapper.insertIfAbsent(batch);
        InventoryBatch saved = batchMapper.findOne(batchQuery(warehouseId, productId, batchNo));
        if (saved == null) {
            throw new ServiceException("批次创建失败");
        }
        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long increase(Long companyId, Long warehouseId, Long productId, Long batchId,
                         BigDecimal qty, BigDecimal unitCost, BigDecimal amount,
                         Integer bizType, Long bizId, Long bizLineId, Date occurredAt) {
        requireWarehouseCompany(companyId, warehouseId);
        Long userId = AuthUtil.getUserId();
        InventoryBalanceMapper.BalanceDTO dto = InventoryBalanceMapper.BalanceDTO.builder()
                .id(IdWorker.getId())
                .companyId(companyId)
                .warehouseId(warehouseId)
                .productId(productId)
                .batchId(batchId == null ? 0L : batchId)
                .qty(qty)
                .unitCost(AmountUtil.nvl(unitCost))
                .amount(AmountUtil.nvl(amount))
                .userId(userId)
                .build();
        balanceMapper.increase(dto);
        return writeTxn(companyId, ErpStatus.InventoryTxnType.IN, bizType, bizId, bizLineId,
                warehouseId, productId, batchId == null ? 0L : batchId, qty, unitCost, amount, occurredAt);
    }

    @Transactional(rollbackFor = Exception.class)
    public DecreaseResult decrease(Long companyId, Long warehouseId, Long productId, Long batchId,
                                   BigDecimal qty, Integer bizType, Long bizId, Long bizLineId, Date occurredAt) {
        requireWarehouseCompany(companyId, warehouseId);
        Long userId = AuthUtil.getUserId();
        InventoryBalanceMapper.BalanceDTO dto = InventoryBalanceMapper.BalanceDTO.builder()
                .companyId(companyId)
                .warehouseId(warehouseId)
                .productId(productId)
                .batchId(batchId == null ? 0L : batchId)
                .qty(qty)
                .userId(userId)
                .build();
        BigDecimal unitCost = balanceMapper.decrease(dto);
        if (unitCost == null) {
            long count = balanceMapper.countByBatch(dto);
            throw new ServiceException(count == 0 ? "库存记录不存在" : "库存不足");
        }
        BigDecimal amount = AmountUtil.amount(qty, unitCost);
        Long txnId = writeTxn(companyId, ErpStatus.InventoryTxnType.OUT, bizType, bizId, bizLineId,
                warehouseId, productId, batchId == null ? 0L : batchId, qty.negate(), unitCost,
                amount.negate(), occurredAt);
        return new DecreaseResult(txnId, unitCost, amount);
    }

    @Transactional(rollbackFor = Exception.class)
    public void reverseIncrease(Long companyId, Long warehouseId, Long productId, Long batchId,
                                BigDecimal qty, BigDecimal amount, Long bizId, Long bizLineId,
                                Date occurredAt) {
        requireWarehouseCompany(companyId, warehouseId);
        Long userId = AuthUtil.getUserId();
        InventoryBalanceMapper.BalanceDTO dto = InventoryBalanceMapper.BalanceDTO.builder()
                .companyId(companyId)
                .warehouseId(warehouseId)
                .productId(productId)
                .batchId(batchId == null ? 0L : batchId)
                .qty(qty)
                .amount(amount)
                .userId(userId)
                .build();
        BigDecimal unitCost = balanceMapper.reverseIncrease(dto);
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
        return batchMapper.findOne(batchQuery(warehouseId, productId, batchNo));
    }

    public InventoryBatch getBatch(Long batchId) {
        return batchId == null || batchId <= 0 ? null : batchMapper.selectById(batchId);
    }

    public boolean hasOutboundAfter(Long warehouseId, Long productId, Long batchId, Date after) {
        InventoryTxnMapper.TxnQuery query = new InventoryTxnMapper.TxnQuery();
        query.setWarehouseId(warehouseId);
        query.setProductId(productId);
        query.setBatchId(batchId == null ? 0L : batchId);
        query.setAfter(after);
        return txnMapper.countOutboundAfter(query) > 0;
    }

    public List<InventoryBalance> listBalance(Long companyId, Long warehouseId, Long productId) {
        InventoryBalanceMapper.BalanceDTO dto = InventoryBalanceMapper.BalanceDTO.builder()
                .companyId(companyId)
                .warehouseId(warehouseId)
                .productId(productId)
                .build();
        return balanceMapper.listAvailable(dto);
    }

    public List<Long> listTxnIds(Integer bizType, Long bizId) {
        return txnMapper.listByBiz(txnQuery(bizType, bizId))
                .stream()
                .map(InventoryTxn::getId)
                .toList();
    }

    public BigDecimal availableQty(Long warehouseId, Long productId) {
        return AmountUtil.nvl(balanceMapper.availableQty(warehouseId, productId));
    }

    private InventoryBatchMapper.BatchQuery batchQuery(Long warehouseId, Long productId, String batchNo) {
        InventoryBatchMapper.BatchQuery query = new InventoryBatchMapper.BatchQuery();
        query.setWarehouseId(warehouseId);
        query.setProductId(productId);
        query.setBatchNo(batchNo);
        return query;
    }

    private InventoryTxnMapper.TxnQuery txnQuery(Integer bizType, Long bizId) {
        InventoryTxnMapper.TxnQuery query = new InventoryTxnMapper.TxnQuery();
        query.setBizType(bizType);
        query.setBizId(bizId);
        return query;
    }

    private void requireWarehouseCompany(Long companyId, Long warehouseId) {
        Warehouse warehouse = warehouseService.getById(warehouseId);
        if (warehouse == null || !Integer.valueOf(1).equals(warehouse.getStatus())) {
            throw new ServiceException("仓库不存在或已停用");
        }
        if (!companyId.equals(warehouse.getCompanyId())) {
            throw new ServiceException("仓库不属于所选公司");
        }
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
        txn.setUnitCost(AmountUtil.nvl(unitCost));
        txn.setAmount(AmountUtil.nvl(amount));
        txn.setOccurredAt(occurredAt == null ? new Date() : occurredAt);
        txnMapper.insert(txn);
        return txn.getId();
    }
}

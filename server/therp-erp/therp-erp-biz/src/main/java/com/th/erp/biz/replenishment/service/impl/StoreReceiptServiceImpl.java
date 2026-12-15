package com.th.erp.biz.replenishment.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.DateUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.jdbc.base.ServiceImpl;
import com.th.common.jdbc.provider.Page;
import com.th.common.security.utils.AuthUtil;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.inventory.entity.InventoryBatch;
import com.th.erp.api.masterdata.entity.Store;
import com.th.erp.api.replenishment.dto.StoreReceiptDTO;
import com.th.erp.api.replenishment.dto.StoreReceiptDiffApproveDTO;
import com.th.erp.api.replenishment.dto.query.StoreReceiptQuery;
import com.th.erp.api.replenishment.entity.InventoryTransfer;
import com.th.erp.api.replenishment.entity.InventoryTransferLine;
import com.th.erp.api.replenishment.entity.ReplenishmentRequest;
import com.th.erp.api.replenishment.entity.StoreReceipt;
import com.th.erp.api.replenishment.entity.StoreReceiptLine;
import com.th.erp.api.replenishment.vo.StoreReceiptVO;
import com.th.erp.biz.common.util.AmountUtil;
import com.th.erp.biz.common.util.ExportUtil;
import com.th.erp.biz.inventory.service.InventoryService;
import com.th.erp.biz.masterdata.service.IStoreService;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.platform.service.ErpConfigService;
import com.th.erp.biz.platform.service.SequenceService;
import com.th.erp.biz.replenishment.mapper.InventoryTransferLineMapper;
import com.th.erp.biz.replenishment.mapper.InventoryTransferMapper;
import com.th.erp.biz.replenishment.mapper.ReplenishmentRequestMapper;
import com.th.erp.biz.replenishment.mapper.StoreReceiptLineMapper;
import com.th.erp.biz.replenishment.mapper.StoreReceiptMapper;
import com.th.erp.biz.replenishment.service.IStoreReceiptService;
import com.th.erp.biz.replenishment.wrapper.StoreReceiptWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 门店收货服务实现
 */
@Service
@RequiredArgsConstructor
public class StoreReceiptServiceImpl extends ServiceImpl<StoreReceiptMapper, StoreReceipt>
        implements IStoreReceiptService {

    private final StoreReceiptLineMapper lineMapper;
    private final InventoryTransferMapper transferMapper;
    private final InventoryTransferLineMapper transferLineMapper;
    private final ReplenishmentRequestMapper requestMapper;
    private final IStoreService storeService;
    private final InventoryService inventoryService;
    private final SequenceService sequenceService;
    private final AuditLogService auditLogService;
    private final DataScopeService dataScopeService;
    private final ErpConfigService configService;

    @Override
    public IPage<StoreReceiptVO> pageList(StoreReceiptQuery query) {
        dataScopeService.applyStoreScope(query);
        StoreReceiptWrapper wrapper = StoreReceiptWrapper.build();
        return wrapper.pageVo(page(Page.create(query), wrapper.lambda(query)));
    }

    @Override
    public void export(StoreReceiptQuery query, HttpServletResponse response) throws IOException {
        dataScopeService.applyStoreScope(query);
        StoreReceiptWrapper wrapper = StoreReceiptWrapper.build();
        query.setSize(10_000);
        ExportUtil.exports("门店收货", wrapper.pageVo(page(Page.create(query), wrapper.lambda(query))).getRecords(),
                StoreReceiptVO.class, response);
    }

    @Override
    public StoreReceiptVO detail(Long id) {
        StoreReceipt receipt = getById(id);
        if (receipt == null) {
            throw new ServiceException("门店收货单不存在");
        }
        dataScopeService.requireStore(receipt.getStoreId());
        StoreReceiptVO vo = BeanUtil.copy(receipt, StoreReceiptVO.class);
        vo.setLines(BeanUtil.copy(lineMapper.listByReceiptId(id), StoreReceiptVO.Line.class));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StoreReceiptVO save(StoreReceiptDTO body) {
        InventoryTransfer transfer = transferMapper.selectById(body.getTransferId());
        if (transfer == null) {
            throw new ServiceException("调拨单不存在");
        }
        dataScopeService.requireStore(transfer.getToStoreId());
        if (transfer.getStatus() != ErpStatus.Transfer.SHIPPED
                && transfer.getStatus() != ErpStatus.Transfer.PARTIALLY_RECEIVED) {
            throw new ServiceException("调拨单状态不允许收货");
        }
        if (!body.getCompanyId().equals(transfer.getCompanyId())) {
            throw new ServiceException("调拨单不属于所选公司");
        }
        Store store = storeService.getById(transfer.getToStoreId());
        if (store == null || !Integer.valueOf(1).equals(store.getStatus())) {
            throw new ServiceException("门店不存在或已停用");
        }
        StoreReceipt receipt;
        if (ObjUtil.isEmpty(body.getId())) {
            receipt = new StoreReceipt();
            receipt.setCompanyId(transfer.getCompanyId());
            receipt.setTransferId(transfer.getId());
            receipt.setStoreId(transfer.getToStoreId());
            receipt.setReceiptNo(sequenceService.nextNo(transfer.getCompanyId(),
                    ErpStatus.SequenceType.STORE_RECEIPT, "SR",
                    DateUtil.format(body.getReceiptDate(), DateUtil.PURE_DATE_PATTERN)));
            receipt.setStatus(ErpStatus.StoreReceipt.DRAFT);
            receipt.setVersion(0);
            receipt.setReceiptDate(body.getReceiptDate());
            receipt.setRemark(body.getRemark());
            save(receipt);
        } else {
            receipt = getById(body.getId());
            if (receipt == null) {
                throw new ServiceException("门店收货单不存在");
            }
            if (receipt.getStatus() != ErpStatus.StoreReceipt.DRAFT) {
                throw new ServiceException("仅草稿收货单可以修改");
            }
            if (!receipt.getTransferId().equals(body.getTransferId())) {
                throw new ServiceException("收货单不允许变更调拨单");
            }
            receipt.setReceiptDate(body.getReceiptDate());
            receipt.setRemark(body.getRemark());
            receipt.setVersion((receipt.getVersion() == null ? 0 : receipt.getVersion()) + 1);
            updateById(receipt);
            lineMapper.deleteByReceiptId(receipt.getId());
        }
        int lineNo = 1;
        Set<Long> transferLineIds = new HashSet<>();
        for (StoreReceiptDTO.Line line : body.getLines()) {
            InventoryTransferLine transferLine = transferLineMapper.selectById(line.getTransferLineId());
            if (transferLine == null || !transfer.getId().equals(transferLine.getTransferId())) {
                throw new ServiceException("调拨明细不存在");
            }
            if (!transferLineIds.add(transferLine.getId())) {
                throw new ServiceException("收货明细存在重复调拨行");
            }
            BigDecimal remaining = AmountUtil.nvl(transferLine.getQty())
                    .subtract(AmountUtil.nvl(transferLine.getReceivedQty()))
                    .subtract(AmountUtil.nvl(transferLine.getDiffQty()));
            if (line.getQty().compareTo(remaining) > 0) {
                throw new ServiceException("实收数量超过发货数量");
            }
            BigDecimal diffQty = remaining.subtract(line.getQty());
            if (diffQty.signum() > 0 && line.getDiffReason() == null) {
                throw new ServiceException("存在收货差异时必须选择差异原因");
            }
            if (diffQty.signum() > 0
                    && !configService.dictValueEnabled("ERP_DIFF_REASON", String.valueOf(line.getDiffReason()))) {
                throw new ServiceException("差异原因已停用或不存在");
            }
            StoreReceiptLine entity = new StoreReceiptLine();
            entity.setReceiptId(receipt.getId());
            entity.setLineNo(lineNo++);
            entity.setTransferLineId(transferLine.getId());
            entity.setProductId(transferLine.getProductId());
            entity.setBatchId(transferLine.getBatchId());
            entity.setQty(line.getQty());
            entity.setDiffQty(diffQty);
            entity.setDiffReason(line.getDiffReason());
            lineMapper.insert(entity);
        }
        auditLogService.record(receipt.getCompanyId(), receipt.getStoreId(), ErpStatus.AuditBizType.STORE_RECEIPT,
                receipt.getId(), ObjUtil.isEmpty(body.getId()) ? ErpStatus.AuditAction.CREATE : ErpStatus.AuditAction.UPDATE,
                null, body);
        return detail(receipt.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StoreReceiptVO confirm(Long id) {
        StoreReceipt receipt = getBaseMapper().selectForUpdate(id);
        if (receipt == null) {
            throw new ServiceException("门店收货单不存在");
        }
        dataScopeService.requireStore(receipt.getStoreId());
        if (receipt.getStatus() == ErpStatus.StoreReceipt.CONFIRMED) {
            return detail(id);
        }
        if (receipt.getStatus() != ErpStatus.StoreReceipt.DRAFT) {
            if (receipt.getStatus() == ErpStatus.StoreReceipt.DIFF_PENDING) {
                throw new ServiceException("收货差异待审批，审批通过后才能确认");
            }
            throw new ServiceException("仅草稿收货单可以确认");
        }
        List<StoreReceiptLine> lines = lineMapper.listByReceiptId(id);
        if (lines.isEmpty()) {
            throw new ServiceException("收货明细不能为空");
        }
        BigDecimal threshold = configService.decimal("ERP_STORE_RECEIPT_DIFF_THRESHOLD", BigDecimal.ZERO)
                .max(BigDecimal.ZERO);
        boolean requiresApproval = lines.stream()
                .map(StoreReceiptLine::getDiffQty)
                .map(AmountUtil::nvl)
                .anyMatch(diff -> diff.compareTo(threshold) > 0);
        if (requiresApproval) {
            receipt.setStatus(ErpStatus.StoreReceipt.DIFF_PENDING);
            receipt.setVersion((receipt.getVersion() == null ? 0 : receipt.getVersion()) + 1);
            updateById(receipt);
            auditLogService.record(receipt.getCompanyId(), receipt.getStoreId(),
                    ErpStatus.AuditBizType.STORE_RECEIPT, id, ErpStatus.AuditAction.SUBMIT,
                    null, "收货差异提交审批");
            return detail(id);
        }
        return confirmInternal(receipt, lines);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StoreReceiptVO approveDiff(Long id, StoreReceiptDiffApproveDTO body) {
        StoreReceipt receipt = getBaseMapper().selectForUpdate(id);
        if (receipt == null) {
            throw new ServiceException("门店收货单不存在");
        }
        dataScopeService.requireStore(receipt.getStoreId());
        if (receipt.getStatus() == ErpStatus.StoreReceipt.DRAFT
                && Boolean.TRUE.equals(body.getApproved())) {
            return confirmInternal(receipt, lineMapper.listByReceiptId(id));
        }
        if (receipt.getStatus() != ErpStatus.StoreReceipt.DIFF_PENDING) {
            throw new ServiceException("当前收货单不是待审批差异状态");
        }
        if (!Boolean.TRUE.equals(body.getApproved())) {
            receipt.setStatus(ErpStatus.StoreReceipt.DRAFT);
            receipt.setVersion((receipt.getVersion() == null ? 0 : receipt.getVersion()) + 1);
            updateById(receipt);
            auditLogService.record(receipt.getCompanyId(), receipt.getStoreId(),
                    ErpStatus.AuditBizType.STORE_RECEIPT, id, ErpStatus.AuditAction.REJECT,
                    null, body);
            return detail(id);
        }
        receipt.setStatus(ErpStatus.StoreReceipt.DRAFT);
        return confirmInternal(receipt, lineMapper.listByReceiptId(id));
    }

    private StoreReceiptVO confirmInternal(StoreReceipt receipt, List<StoreReceiptLine> lines) {
        Long id = receipt.getId();
        InventoryTransfer transfer = transferMapper.selectForUpdate(receipt.getTransferId());
        if (transfer == null) {
            throw new ServiceException("调拨单不存在");
        }
        if (transfer.getStatus() != ErpStatus.Transfer.SHIPPED
                && transfer.getStatus() != ErpStatus.Transfer.PARTIALLY_RECEIVED) {
            throw new ServiceException("调拨单状态不允许收货");
        }
        for (StoreReceiptLine line : lines) {
            InventoryTransferLine transferLine = transferLineMapper.selectById(line.getTransferLineId());
            if (transferLine == null) {
                throw new ServiceException("调拨明细不存在");
            }
            BigDecimal remaining = AmountUtil.nvl(transferLine.getQty())
                    .subtract(AmountUtil.nvl(transferLine.getReceivedQty()))
                    .subtract(AmountUtil.nvl(transferLine.getDiffQty()));
            if (line.getQty().compareTo(remaining) > 0) {
                throw new ServiceException("实收数量超过发货数量");
            }
            if (line.getQty().signum() > 0) {
                Long storeBatchId = line.getBatchId();
                if (line.getBatchId() != null && line.getBatchId() > 0) {
                    InventoryBatch sourceBatch = inventoryService.getBatch(line.getBatchId());
                    if (sourceBatch == null) {
                        throw new ServiceException("调拨批次不存在");
                    }
                    InventoryBatch storeBatch = inventoryService.getOrCreateBatch(
                            receipt.getCompanyId(), transfer.getToWarehouseId(), line.getProductId(),
                            sourceBatch.getBatchNo(), sourceBatch.getProductionDate(),
                            sourceBatch.getExpiryDate());
                    storeBatchId = storeBatch == null ? 0L : storeBatch.getId();
                }
                inventoryService.increase(receipt.getCompanyId(), transfer.getToWarehouseId(),
                        line.getProductId(), storeBatchId, line.getQty(),
                        transferLine.getUnitCost(), AmountUtil.amount(line.getQty(), transferLine.getUnitCost()),
                        ErpStatus.InventoryBizType.TRANSFER_IN, receipt.getId(), line.getId(),
                        receipt.getReceiptDate());
                if (!Objects.equals(line.getBatchId(), storeBatchId)) {
                    line.setBatchId(storeBatchId);
                    lineMapper.updateById(line);
                }
            }
            transferLine.setReceivedQty(AmountUtil.nvl(transferLine.getReceivedQty()).add(line.getQty()));
            transferLine.setDiffQty(AmountUtil.nvl(transferLine.getDiffQty()).add(AmountUtil.nvl(line.getDiffQty())));
            transferLineMapper.updateById(transferLine);
        }
        List<InventoryTransferLine> allLines = transferLineMapper.listByTransferId(transfer.getId());
        boolean received = allLines.stream().allMatch(line ->
                AmountUtil.nvl(line.getReceivedQty()).add(AmountUtil.nvl(line.getDiffQty()))
                        .compareTo(AmountUtil.nvl(line.getQty())) >= 0);
        transfer.setStatus(received ? ErpStatus.Transfer.RECEIVED : ErpStatus.Transfer.PARTIALLY_RECEIVED);
        transfer.setVersion((transfer.getVersion() == null ? 0 : transfer.getVersion()) + 1);
        transferMapper.updateById(transfer);
        if (received) {
            ReplenishmentRequest request = requestMapper.selectById(transfer.getRequestId());
            if (request != null) {
                request.setStatus(ErpStatus.Replenishment.RECEIVED);
                request.setVersion((request.getVersion() == null ? 0 : request.getVersion()) + 1);
                requestMapper.updateById(request);
            }
        }
        receipt.setStatus(ErpStatus.StoreReceipt.CONFIRMED);
        receipt.setConfirmedBy(AuthUtil.getUserId());
        receipt.setConfirmedAt(DateUtil.now());
        receipt.setVersion((receipt.getVersion() == null ? 0 : receipt.getVersion()) + 1);
        updateById(receipt);
        auditLogService.record(receipt.getCompanyId(), receipt.getStoreId(), ErpStatus.AuditBizType.STORE_RECEIPT,
                id, ErpStatus.AuditAction.CONFIRM, null, receipt);
        return detail(id);
    }
}

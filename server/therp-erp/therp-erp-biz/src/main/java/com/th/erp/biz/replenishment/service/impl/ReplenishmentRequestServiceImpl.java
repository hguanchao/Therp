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
import com.th.erp.api.inventory.entity.InventoryBalance;
import com.th.erp.api.inventory.entity.InventoryBatch;
import com.th.erp.api.masterdata.entity.Company;
import com.th.erp.api.masterdata.entity.Product;
import com.th.erp.api.masterdata.entity.Store;
import com.th.erp.api.masterdata.entity.Warehouse;
import com.th.erp.api.replenishment.dto.ReplenishmentApproveDTO;
import com.th.erp.api.replenishment.dto.ReplenishmentRequestDTO;
import com.th.erp.api.replenishment.dto.ReplenishmentShipDTO;
import com.th.erp.api.replenishment.dto.query.ReplenishmentRequestQuery;
import com.th.erp.api.replenishment.entity.InventoryTransfer;
import com.th.erp.api.replenishment.entity.InventoryTransferLine;
import com.th.erp.api.replenishment.entity.ReplenishmentRequest;
import com.th.erp.api.replenishment.entity.ReplenishmentRequestLine;
import com.th.erp.api.replenishment.vo.InventoryTransferVO;
import com.th.erp.api.replenishment.vo.ReplenishmentRequestVO;
import com.th.erp.biz.common.util.AmountUtil;
import com.th.erp.biz.inventory.service.InventoryService;
import com.th.erp.biz.inventory.mapper.InventoryBatchMapper;
import com.th.erp.biz.masterdata.service.ICompanyService;
import com.th.erp.biz.masterdata.service.IProductService;
import com.th.erp.biz.masterdata.service.IStoreService;
import com.th.erp.biz.masterdata.service.IWarehouseService;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.platform.service.SequenceService;
import com.th.erp.biz.replenishment.mapper.InventoryTransferLineMapper;
import com.th.erp.biz.replenishment.mapper.InventoryTransferMapper;
import com.th.erp.biz.replenishment.mapper.ReplenishmentRequestLineMapper;
import com.th.erp.biz.replenishment.mapper.ReplenishmentRequestMapper;
import com.th.erp.biz.replenishment.service.IInventoryTransferService;
import com.th.erp.biz.replenishment.service.IReplenishmentRequestService;
import com.th.erp.biz.replenishment.wrapper.ReplenishmentRequestWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 补货申请服务实现
 */
@Service
@RequiredArgsConstructor
public class ReplenishmentRequestServiceImpl
        extends ServiceImpl<ReplenishmentRequestMapper, ReplenishmentRequest>
        implements IReplenishmentRequestService {

    private final ReplenishmentRequestLineMapper lineMapper;
    private final InventoryTransferMapper transferMapper;
    private final InventoryTransferLineMapper transferLineMapper;
    private final ICompanyService companyService;
    private final IStoreService storeService;
    private final IWarehouseService warehouseService;
    private final IProductService productService;
    private final InventoryService inventoryService;
    private final InventoryBatchMapper batchMapper;
    private final IInventoryTransferService inventoryTransferService;
    private final SequenceService sequenceService;
    private final AuditLogService auditLogService;
    private final DataScopeService dataScopeService;

    @Override
    public IPage<ReplenishmentRequestVO> pageList(ReplenishmentRequestQuery query) {
        dataScopeService.applyStoreScope(query);
        ReplenishmentRequestWrapper wrapper = ReplenishmentRequestWrapper.build();
        return wrapper.pageVo(page(Page.create(query), wrapper.lambda(query)));
    }

    @Override
    public ReplenishmentRequestVO detail(Long id) {
        ReplenishmentRequest request = getById(id);
        if (request == null) {
            throw new ServiceException("补货申请不存在");
        }
        dataScopeService.requireStore(request.getStoreId());
        ReplenishmentRequestVO vo = BeanUtil.copy(request, ReplenishmentRequestVO.class);
        vo.setLines(BeanUtil.copy(lineMapper.listByRequestId(id), ReplenishmentRequestVO.Line.class));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReplenishmentRequestVO save(ReplenishmentRequestDTO body) {
        dataScopeService.requireStore(body.getStoreId());
        Company company = companyService.getById(body.getCompanyId());
        if (company == null || !Integer.valueOf(1).equals(company.getStatus())) {
            throw new ServiceException("所属公司不存在或已停用");
        }
        Store store = storeService.getById(body.getStoreId());
        if (store == null || !Integer.valueOf(1).equals(store.getStatus())) {
            throw new ServiceException("门店不存在或已停用");
        }
        if (!body.getCompanyId().equals(store.getCompanyId())) {
            throw new ServiceException("门店不属于所选公司");
        }
        Warehouse storeWarehouse = storeWarehouse(store.getId());
        ReplenishmentRequest request;
        if (ObjUtil.isEmpty(body.getId())) {
            request = new ReplenishmentRequest();
            request.setCompanyId(body.getCompanyId());
            request.setStoreId(body.getStoreId());
            request.setRequestNo(sequenceService.nextNo(body.getCompanyId(),
                    ErpStatus.SequenceType.REPLENISHMENT, "RQ",
                    DateUtil.format(body.getRequestDate(), DateUtil.PURE_DATE_PATTERN)));
            request.setStatus(ErpStatus.Replenishment.DRAFT);
            request.setVersion(0);
            request.setRequestDate(body.getRequestDate());
            request.setRemark(body.getRemark());
            save(request);
        } else {
            request = getById(body.getId());
            if (request == null) {
                throw new ServiceException("补货申请不存在");
            }
            if (request.getStatus() != ErpStatus.Replenishment.DRAFT) {
                throw new ServiceException("仅草稿补货申请可以修改");
            }
            request.setRequestDate(body.getRequestDate());
            request.setRemark(body.getRemark());
            request.setVersion((request.getVersion() == null ? 0 : request.getVersion()) + 1);
            updateById(request);
            lineMapper.deleteByRequestId(request.getId());
        }
        Set<Long> productIds = new HashSet<>();
        int lineNo = 1;
        for (ReplenishmentRequestDTO.Line line : body.getLines()) {
            Product product = productService.getById(line.getProductId());
            if (product == null || !Integer.valueOf(1).equals(product.getStatus())) {
                throw new ServiceException("商品不存在或已停用");
            }
            if (!productIds.add(line.getProductId())) {
                throw new ServiceException("补货明细存在重复商品");
            }
            BigDecimal currentQty = inventoryService.availableQty(storeWarehouse.getId(), line.getProductId());
            InventoryTransferLineMapper.TransferLineQuery inTransitQuery = new InventoryTransferLineMapper.TransferLineQuery();
            inTransitQuery.setStoreId(request.getStoreId());
            inTransitQuery.setProductId(line.getProductId());
            BigDecimal inTransitQty = transferLineMapper.inTransitQty(inTransitQuery);
            BigDecimal suggestedQty = line.getRequestQty().subtract(currentQty).subtract(inTransitQty);
            if (suggestedQty.signum() < 0) {
                suggestedQty = BigDecimal.ZERO;
            }
            ReplenishmentRequestLine entity = new ReplenishmentRequestLine();
            entity.setRequestId(request.getId());
            entity.setLineNo(lineNo++);
            entity.setProductId(line.getProductId());
            entity.setCurrentQty(currentQty);
            entity.setInTransitQty(inTransitQty);
            entity.setSuggestedQty(suggestedQty);
            entity.setRequestQty(line.getRequestQty());
            lineMapper.insert(entity);
        }
        auditLogService.record(request.getCompanyId(), request.getStoreId(), ErpStatus.AuditBizType.REPLENISHMENT,
                request.getId(), ObjUtil.isEmpty(body.getId()) ? ErpStatus.AuditAction.CREATE : ErpStatus.AuditAction.UPDATE,
                null, body);
        return detail(request.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReplenishmentRequestVO submit(Long id) {
        ReplenishmentRequest request = getById(id);
        if (request == null) {
            throw new ServiceException("补货申请不存在");
        }
        dataScopeService.requireStore(request.getStoreId());
        if (request.getStatus() != ErpStatus.Replenishment.DRAFT) {
            throw new ServiceException("仅草稿补货申请可以提交");
        }
        request.setStatus(ErpStatus.Replenishment.SUBMITTED);
        request.setSubmittedBy(AuthUtil.getUserId());
        request.setSubmittedAt(DateUtil.now());
        request.setVersion((request.getVersion() == null ? 0 : request.getVersion()) + 1);
        updateById(request);
        auditLogService.record(request.getCompanyId(), request.getStoreId(), ErpStatus.AuditBizType.REPLENISHMENT,
                id, ErpStatus.AuditAction.SUBMIT, null, request);
        return detail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReplenishmentRequestVO approve(Long id, ReplenishmentApproveDTO body) {
        ReplenishmentRequest request = getById(id);
        if (request == null) {
            throw new ServiceException("补货申请不存在");
        }
        dataScopeService.requireStore(request.getStoreId());
        if (request.getStatus() != ErpStatus.Replenishment.SUBMITTED) {
            throw new ServiceException("仅已提交补货申请可以审批");
        }
        List<ReplenishmentRequestLine> lines = lineMapper.listByRequestId(id);
        Map<Long, BigDecimal> approved = new HashMap<>();
        if (body != null && body.getLines() != null) {
            Set<Long> lineIds = lines.stream().map(ReplenishmentRequestLine::getId).collect(Collectors.toSet());
            for (ReplenishmentApproveDTO.Line line : body.getLines()) {
                if (!lineIds.contains(line.getLineId())) {
                    throw new ServiceException("补货明细不属于当前补货申请");
                }
                approved.put(line.getLineId(), line.getApprovedQty());
            }
        }
        boolean anyApproved = false;
        for (ReplenishmentRequestLine line : lines) {
            BigDecimal qty = approved.getOrDefault(line.getId(), line.getRequestQty());
            if (qty.compareTo(line.getRequestQty()) > 0) {
                throw new ServiceException("审批数量不得超过申请数量");
            }
            anyApproved = anyApproved || qty.signum() > 0;
            line.setApprovedQty(qty);
            lineMapper.updateById(line);
        }
        if (!anyApproved) {
            throw new ServiceException("至少需要审批一条补货明细");
        }
        request.setStatus(ErpStatus.Replenishment.APPROVED);
        request.setApprovedBy(AuthUtil.getUserId());
        request.setApprovedAt(DateUtil.now());
        request.setApproveRemark(body == null ? null : body.getApproveRemark());
        request.setVersion((request.getVersion() == null ? 0 : request.getVersion()) + 1);
        updateById(request);
        auditLogService.record(request.getCompanyId(), request.getStoreId(), ErpStatus.AuditBizType.REPLENISHMENT,
                id, ErpStatus.AuditAction.APPROVE, null, request);
        return detail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InventoryTransferVO ship(Long id, ReplenishmentShipDTO body) {
        ReplenishmentRequest request = getBaseMapper().selectForUpdate(id);
        if (request == null) {
            throw new ServiceException("补货申请不存在");
        }
        dataScopeService.requireStore(request.getStoreId());
        if (request.getStatus() != ErpStatus.Replenishment.APPROVED) {
            throw new ServiceException("仅已审批补货申请可以调拨出库");
        }
        Warehouse fromWarehouse = resolveDistributionWarehouse(request.getCompanyId(),
                body == null ? null : body.getFromWarehouseId());
        Warehouse toWarehouse = storeWarehouse(request.getStoreId());
        List<ReplenishmentRequestLine> lines = lineMapper.listByRequestId(id);
        Map<Long, Long> batchSelections = new HashMap<>();
        if (body != null && body.getLines() != null) {
            for (ReplenishmentShipDTO.Line line : body.getLines()) {
                if (line.getBatchId() != null) {
                    batchSelections.put(line.getRequestLineId(), line.getBatchId());
                }
            }
        }
        InventoryTransfer transfer = new InventoryTransfer();
        transfer.setCompanyId(request.getCompanyId());
        transfer.setTransferNo(sequenceService.nextNo(request.getCompanyId(),
                ErpStatus.SequenceType.TRANSFER, "TR",
                DateUtil.format(DateUtil.now(), DateUtil.PURE_DATE_PATTERN)));
        transfer.setRequestId(request.getId());
        transfer.setFromWarehouseId(fromWarehouse.getId());
        transfer.setToStoreId(request.getStoreId());
        transfer.setToWarehouseId(toWarehouse.getId());
        transfer.setStatus(ErpStatus.Transfer.SHIPPED);
        transfer.setShipDate(DateUtil.now());
        transfer.setShippedBy(AuthUtil.getUserId());
        transfer.setShippedAt(DateUtil.now());
        transfer.setRemark(request.getRemark());
        transfer.setVersion(0);
        transferMapper.insert(transfer);
        int lineNo = 1;
        boolean anyShipped = false;
        for (ReplenishmentRequestLine line : lines) {
            BigDecimal qty = AmountUtil.nvl(line.getApprovedQty());
            if (qty.signum() <= 0) {
                continue;
            }
            List<BalanceAllocation> allocations = allocateBalances(request.getCompanyId(),
                    fromWarehouse.getId(), line.getProductId(), batchSelections.get(line.getId()), qty);
            for (BalanceAllocation allocation : allocations) {
                anyShipped = true;
                InventoryTransferLine transferLine = new InventoryTransferLine();
                transferLine.setTransferId(transfer.getId());
                transferLine.setLineNo(lineNo++);
                transferLine.setProductId(line.getProductId());
                transferLine.setBatchId(allocation.balance().getBatchId());
                transferLine.setQty(allocation.qty());
                transferLine.setReceivedQty(BigDecimal.ZERO);
                transferLine.setUnitCost(allocation.balance().getUnitCost());
                transferLine.setAmount(AmountUtil.amount(allocation.qty(),
                        allocation.balance().getUnitCost()));
                transferLineMapper.insert(transferLine);
                InventoryService.DecreaseResult result = inventoryService.decrease(request.getCompanyId(),
                        fromWarehouse.getId(), line.getProductId(), allocation.balance().getBatchId(),
                        allocation.qty(), ErpStatus.InventoryBizType.TRANSFER_OUT, transfer.getId(),
                        transferLine.getId(), transfer.getShipDate());
                transferLine.setUnitCost(result.unitCost());
                transferLine.setAmount(result.amount());
                transferLineMapper.updateById(transferLine);
            }
        }
        if (!anyShipped) {
            throw new ServiceException("没有可出库的审批数量");
        }
        request.setStatus(ErpStatus.Replenishment.SHIPPED);
        request.setVersion((request.getVersion() == null ? 0 : request.getVersion()) + 1);
        updateById(request);
        auditLogService.record(request.getCompanyId(), request.getStoreId(), ErpStatus.AuditBizType.TRANSFER,
                transfer.getId(), ErpStatus.AuditAction.POST, null, transfer);
        return inventoryTransferService.detail(transfer.getId());
    }

    private Warehouse storeWarehouse(Long storeId) {
        Warehouse warehouse = warehouseService.getOne(Wrappers.<Warehouse>lambdaQuery()
                .eq(Warehouse::getStoreId, storeId)
                .eq(Warehouse::getWarehouseType, ErpStatus.WarehouseType.STORE)
                .eq(Warehouse::getStatus, 1)
                .last("LIMIT 1"));
        if (warehouse == null) {
            throw new ServiceException("门店未绑定门店仓");
        }
        return warehouse;
    }

    private Warehouse resolveDistributionWarehouse(Long companyId, Long warehouseId) {
        Warehouse warehouse;
        if (warehouseId == null) {
            warehouse = warehouseService.getOne(Wrappers.<Warehouse>lambdaQuery()
                    .eq(Warehouse::getCompanyId, companyId)
                    .eq(Warehouse::getWarehouseType, ErpStatus.WarehouseType.DISTRIBUTION)
                    .eq(Warehouse::getStatus, 1)
                    .last("LIMIT 1"));
        } else {
            warehouse = warehouseService.getById(warehouseId);
        }
        if (warehouse == null || !companyId.equals(warehouse.getCompanyId())
                || warehouse.getWarehouseType() != ErpStatus.WarehouseType.DISTRIBUTION) {
            throw new ServiceException("配送仓不存在或不可用");
        }
        return warehouse;
    }

    private List<BalanceAllocation> allocateBalances(Long companyId, Long warehouseId, Long productId,
                                                     Long batchId, BigDecimal qty) {
        List<InventoryBalance> balances = inventoryService.listBalance(companyId, warehouseId, productId);
        Map<Long, InventoryBatch> batches = batchMapper.selectByIds(balances.stream()
                        .map(InventoryBalance::getBatchId)
                        .filter(id -> id != null && id > 0)
                        .distinct()
                        .toList())
                .stream()
                .collect(Collectors.toMap(InventoryBatch::getId, Function.identity()));
        LocalDate today = LocalDate.now();
        Map<Long, InventoryBatch> finalBatches = batches;
        if (batchId != null) {
            InventoryBatch selected = finalBatches.get(batchId);
            if (batchId > 0 && selected != null && expired(selected, today)) {
                throw new ServiceException("所选批次已过期");
            }
            balances = balances.stream()
                    .filter(balance -> batchId.equals(balance.getBatchId()))
                    .toList();
        } else {
            balances = balances.stream()
                    .filter(balance -> {
                        InventoryBatch batch = finalBatches.get(balance.getBatchId());
                        return batch == null || !expired(batch, today);
                    })
                    .sorted(Comparator
                            .comparing((InventoryBalance balance) -> {
                                InventoryBatch batch = finalBatches.get(balance.getBatchId());
                                return batch == null ? null : batch.getExpiryDate();
                            }, Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(InventoryBalance::getBatchId))
                    .toList();
        }
        BigDecimal remaining = qty;
        List<BalanceAllocation> allocations = new ArrayList<>();
        for (InventoryBalance balance : balances) {
            if (remaining.signum() <= 0) {
                break;
            }
            BigDecimal take = remaining.min(AmountUtil.nvl(balance.getQty()));
            if (take.signum() <= 0) {
                continue;
            }
            allocations.add(new BalanceAllocation(balance, take));
            remaining = remaining.subtract(take);
        }
        if (remaining.signum() > 0) {
            throw new ServiceException("可分配库存不足");
        }
        return allocations;
    }

    private boolean expired(InventoryBatch batch, LocalDate today) {
        return batch.getExpiryDate() != null
                && batch.getExpiryDate().toInstant().atZone(ZoneId.systemDefault())
                .toLocalDate().isBefore(today);
    }

    private record BalanceAllocation(InventoryBalance balance, BigDecimal qty) {
    }
}

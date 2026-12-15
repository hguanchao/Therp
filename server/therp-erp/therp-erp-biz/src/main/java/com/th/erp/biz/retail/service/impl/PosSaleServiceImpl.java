package com.th.erp.biz.retail.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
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
import com.th.erp.api.masterdata.entity.Product;
import com.th.erp.api.masterdata.entity.Store;
import com.th.erp.api.masterdata.entity.StoreProduct;
import com.th.erp.api.masterdata.entity.Warehouse;
import com.th.erp.api.retail.dto.PosReturnDTO;
import com.th.erp.api.retail.dto.PosSaleDTO;
import com.th.erp.api.retail.dto.query.PosProductQuery;
import com.th.erp.api.retail.dto.query.PosSaleQuery;
import com.th.erp.api.retail.dto.query.PosStockQuery;
import com.th.erp.api.retail.entity.PosPayment;
import com.th.erp.api.retail.entity.PosSale;
import com.th.erp.api.retail.entity.PosSaleLine;
import com.th.erp.api.retail.entity.PosShift;
import com.th.erp.api.retail.vo.PosProductVO;
import com.th.erp.api.retail.vo.PosSalePostVO;
import com.th.erp.api.retail.vo.PosSaleVO;
import com.th.erp.api.retail.vo.PosStockVO;
import com.th.erp.biz.common.util.AmountUtil;
import com.th.erp.biz.inventory.mapper.InventoryBatchMapper;
import com.th.erp.biz.inventory.service.InventoryService;
import com.th.erp.biz.masterdata.service.IProductService;
import com.th.erp.biz.masterdata.service.IStoreProductService;
import com.th.erp.biz.masterdata.service.IStoreService;
import com.th.erp.biz.masterdata.service.IWarehouseService;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.platform.service.ErpConfigService;
import com.th.erp.biz.platform.service.SequenceService;
import com.th.erp.biz.retail.mapper.PosCatalogMapper;
import com.th.erp.biz.retail.mapper.PosPaymentMapper;
import com.th.erp.biz.retail.mapper.PosSaleLineMapper;
import com.th.erp.biz.retail.mapper.PosSaleMapper;
import com.th.erp.biz.retail.mapper.PosShiftMapper;
import com.th.erp.biz.retail.service.IPosSaleService;
import com.th.erp.biz.retail.wrapper.PosSaleWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * POS 销售服务实现
 */
@Service
@RequiredArgsConstructor
public class PosSaleServiceImpl extends ServiceImpl<PosSaleMapper, PosSale> implements IPosSaleService {

    private final PosSaleLineMapper lineMapper;
    private final PosPaymentMapper paymentMapper;
    private final PosShiftMapper shiftMapper;
    private final PosCatalogMapper catalogMapper;
    private final InventoryBatchMapper batchMapper;
    private final IStoreService storeService;
    private final IProductService productService;
    private final IStoreProductService storeProductService;
    private final IWarehouseService warehouseService;
    private final InventoryService inventoryService;
    private final SequenceService sequenceService;
    private final AuditLogService auditLogService;
    private final DataScopeService dataScopeService;
    private final ErpConfigService configService;

    @Override
    public List<PosProductVO> products(PosProductQuery query) {
        dataScopeService.requireStore(query.getStoreId());
        Store store = requireStore(query.getStoreId());
        Warehouse warehouse = storeWarehouse(store.getId());
        PosCatalogMapper.CatalogQuery catalogQuery = new PosCatalogMapper.CatalogQuery();
        catalogQuery.setStoreId(store.getId());
        catalogQuery.setWarehouseId(warehouse.getId());
        catalogQuery.setKeyword(trim(query.getKeyword()));
        catalogQuery.setBarcode(trim(query.getBarcode()));
        List<PosProductVO> products = catalogMapper.listProducts(catalogQuery);
        if (products.isEmpty()) {
            return products;
        }
        PosCatalogMapper.CatalogQuery stockAllQuery = new PosCatalogMapper.CatalogQuery();
        stockAllQuery.setWarehouseId(warehouse.getId());
        stockAllQuery.setProductIds(products.stream()
                .map(PosProductVO::getProductId)
                .distinct()
                .toList());
        List<PosStockVO> stockRows = catalogMapper.listStock(stockAllQuery);
        Map<Long, List<PosStockVO>> stockByProduct = stockRows.stream()
                .collect(Collectors.groupingBy(PosStockVO::getProductId));
        for (PosProductVO product : products) {
            List<PosStockVO> rows = stockByProduct.getOrDefault(product.getProductId(), List.of());
            BigDecimal totalStock = rows.stream()
                    .map(row -> AmountUtil.nvl(row.getQty()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal available = rows.stream()
                    .filter(row -> !isExpired(row.getExpiryDate()))
                    .map(row -> AmountUtil.nvl(row.getQty()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            product.setStockQty(available);
            if (!Integer.valueOf(1).equals(product.getProductStatus())) {
                product.setSaleable(false);
                product.setHint("商品已停用");
            } else if (!Integer.valueOf(1).equals(product.getStoreProductStatus())) {
                product.setSaleable(false);
                product.setHint("门店商品已停售");
            } else if (!Boolean.TRUE.equals(product.getEffectiveActive())) {
                product.setSaleable(false);
                product.setHint("零售价尚未生效或已过期");
            } else if (available.signum() <= 0) {
                product.setSaleable(false);
                product.setHint(totalStock.signum() > 0 ? "可用批次已过期" : "无库存");
            } else {
                product.setSaleable(true);
                product.setHint(null);
            }
        }
        return products;
    }

    @Override
    public List<PosStockVO> stock(PosStockQuery query) {
        dataScopeService.requireStore(query.getStoreId());
        Store store = requireStore(query.getStoreId());
        Warehouse warehouse = storeWarehouse(store.getId());
        PosCatalogMapper.CatalogQuery stockQuery = new PosCatalogMapper.CatalogQuery();
        stockQuery.setWarehouseId(warehouse.getId());
        stockQuery.setProductId(query.getProductId());
        stockQuery.setKeyword(trim(query.getKeyword()));
        List<PosStockVO> rows = catalogMapper.listStock(stockQuery);
        LocalDate today = LocalDate.now();
        for (PosStockVO row : rows) {
            row.setExpired(isExpired(row.getExpiryDate()));
        }
        if (Boolean.TRUE.equals(query.getExpiryWarnOnly())) {
            return rows.stream()
                    .filter(row -> Boolean.TRUE.equals(row.getExpired()) || isWithinWarnDays(row, today))
                    .toList();
        }
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PosSalePostVO createSale(PosSaleDTO body, boolean offlineSync) {
        dataScopeService.requireStore(body.getStoreId());
        return createSaleInternal(body, offlineSync, false);
    }

    private PosSalePostVO createSaleInternal(PosSaleDTO body, boolean offlineSync, boolean retried) {
        PosSale existing = getBaseMapper().selectByClientSaleId(clientSaleQuery(body.getStoreId(), body.getClientSaleId()));
        if (existing != null) {
            if (Integer.valueOf(ErpStatus.SyncStatus.CONFLICT).equals(existing.getSyncStatus())) {
                throw new ServiceException("该离线销售存在库存冲突，请先处理冲突后重试");
            }
            return toPost(existing);
        }
        Store store = requireStore(body.getStoreId());
        boolean offline = offlineSync || Boolean.TRUE.equals(body.getOffline());
        PosShift shift = requireOpenShift(body.getShiftId(), store.getId(), offline);
        Warehouse warehouse = storeWarehouse(store.getId());
        Date bizDate = body.getBizDate() == null ? startOfDay(new Date()) : body.getBizDate();
        if (offline && body.getPayments().stream()
                .anyMatch(payment -> !Integer.valueOf(ErpStatus.PaymentMethod.CASH).equals(payment.getMethod()))) {
            throw new ServiceException("离线销售仅支持现金支付");
        }
        List<Allocation> allocations = resolveSaleAllocations(store, warehouse, body.getItems(), offline);
        BigDecimal grossAmount = allocations.stream()
                .map(Allocation::grossAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal netAmount = allocations.stream()
                .map(Allocation::netAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal taxAmount = grossAmount.subtract(netAmount);
        validatePayments(body.getPayments(), grossAmount, false);

        PosSale sale = new PosSale();
        sale.setCompanyId(store.getCompanyId());
        sale.setStoreId(store.getId());
        sale.setShiftId(shift.getId());
        sale.setSaleNo(sequenceService.nextNo(store.getCompanyId(), ErpStatus.SequenceType.POS_SALE,
                "PS", DateUtil.format(bizDate, DateUtil.PURE_DATE_PATTERN)));
        sale.setClientSaleId(body.getClientSaleId());
        sale.setSaleType(ErpStatus.PosSaleType.SALE);
        sale.setBizDate(bizDate);
        sale.setStatus(ErpStatus.PosSale.COMPLETED);
        sale.setGrossAmount(grossAmount);
        sale.setDiscountAmount(BigDecimal.ZERO);
        sale.setNetAmount(netAmount);
        sale.setTaxAmount(taxAmount);
        sale.setCostAmount(BigDecimal.ZERO);
        sale.setOfflineFlag(offline ? 1 : 0);
        sale.setSyncStatus(ErpStatus.SyncStatus.SYNCED);
        sale.setVersion(0);
        PosSale conflicted = insertSale(sale, store.getId(), body.getClientSaleId());
        if (conflicted != null) {
            return toPost(conflicted);
        }

        BigDecimal costAmount = BigDecimal.ZERO;
        int lineNo = 1;
        for (Allocation allocation : allocations) {
            PosSaleLine line = new PosSaleLine();
            line.setSaleId(sale.getId());
            line.setLineNo(lineNo++);
            line.setProductId(allocation.product().getId());
            line.setBatchId(allocation.balance().getBatchId());
            line.setQty(allocation.qty());
            line.setRetailPrice(allocation.retailPrice());
            line.setNetAmount(allocation.netAmount());
            line.setTaxRate(AmountUtil.nvl(allocation.product().getTaxRate()));
            line.setTaxAmount(allocation.taxAmount());
            line.setCostUnit(BigDecimal.ZERO);
            line.setCostAmount(BigDecimal.ZERO);
            lineMapper.insert(line);
            InventoryService.DecreaseResult result = inventoryService.decrease(store.getCompanyId(),
                    warehouse.getId(), allocation.product().getId(), allocation.balance().getBatchId(),
                    allocation.qty(), ErpStatus.InventoryBizType.SALE_OUT, sale.getId(), line.getId(), bizDate);
            line.setCostUnit(result.unitCost());
            line.setCostAmount(result.amount());
            lineMapper.updateById(line);
            costAmount = costAmount.add(result.amount());
        }
        sale.setCostAmount(costAmount);
        updateById(sale);
        savePayments(sale.getId(), body.getPayments(), false);
        if (offline && shift.getStatus() == ErpStatus.PosShift.CLOSED) {
            refreshClosedShiftCash(shift);
        }
        auditLogService.record(sale.getCompanyId(), sale.getStoreId(), ErpStatus.AuditBizType.POS_SALE,
                sale.getId(), ErpStatus.AuditAction.CREATE, null, body);
        return toPost(sale);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PosSalePostVO createReturn(PosReturnDTO body, boolean offlineSync) {
        dataScopeService.requireStore(body.getStoreId());
        PosSale existing = getBaseMapper().selectByClientSaleId(clientSaleQuery(body.getStoreId(), body.getClientSaleId()));
        if (existing != null) {
            if (Integer.valueOf(ErpStatus.SyncStatus.CONFLICT).equals(existing.getSyncStatus())) {
                throw new ServiceException("该离线销售存在库存冲突，请先处理冲突后重试");
            }
            return toPost(existing);
        }
        Store store = requireStore(body.getStoreId());
        PosShift shift = requireOpenShift(body.getShiftId(), store.getId(), offlineSync);
        Warehouse warehouse = storeWarehouse(store.getId());
        PosSale original = getBaseMapper().selectForUpdate(body.getOriginalSaleId());
        if (original == null || !store.getId().equals(original.getStoreId())
                || !Integer.valueOf(ErpStatus.PosSaleType.SALE).equals(original.getSaleType())) {
            throw new ServiceException(40910, "原销售单不存在或不可退");
        }
        if (original.getStatus() != ErpStatus.PosSale.COMPLETED
                && original.getStatus() != ErpStatus.PosSale.PARTIALLY_RETURNED) {
            throw new ServiceException(40910, "原销售单不可退");
        }
        if (original.getDailyId() != null) {
            throw new ServiceException("原销售单已日结锁定，不能退货");
        }
        List<PosSaleLine> originalLines = lineMapper.listBySaleId(original.getId());
        Map<Long, BigDecimal> originalQtyByProduct = originalLines.stream()
                .collect(Collectors.groupingBy(PosSaleLine::getProductId,
                        Collectors.reducing(BigDecimal.ZERO, PosSaleLine::getQty, BigDecimal::add)));
        Map<String, BigDecimal> originalQtyByBatch = originalLines.stream()
                .collect(Collectors.groupingBy(line -> batchKey(line.getProductId(), line.getBatchId()),
                        Collectors.reducing(BigDecimal.ZERO, PosSaleLine::getQty, BigDecimal::add)));
        Map<String, BigDecimal> returnedByBatch = new HashMap<>();
        for (PosSaleLine line : originalLines) {
            returnedByBatch.computeIfAbsent(batchKey(line.getProductId(), line.getBatchId()), key ->
                    AmountUtil.nvl(lineMapper.returnedQtyByProductBatch(returnedBatchQuery(
                            original.getId(), line.getProductId(), line.getBatchId()))));
        }
        List<ReturnAllocation> allocations = new ArrayList<>();
        Set<Long> productIds = new HashSet<>();
        for (PosReturnDTO.Item item : body.getItems()) {
            if (!productIds.add(item.getProductId())) {
                throw new ServiceException("退货明细存在重复商品");
            }
            BigDecimal originalQty = originalQtyByProduct.get(item.getProductId());
            if (originalQty == null) {
                throw new ServiceException("退货商品不在原销售单中");
            }
            PosSaleLineMapper.SaleLineQuery returnedQuery = new PosSaleLineMapper.SaleLineQuery();
            returnedQuery.setOriginalSaleId(original.getId());
            returnedQuery.setProductId(item.getProductId());
            BigDecimal returned = AmountUtil.nvl(lineMapper.returnedQty(returnedQuery));
            if (item.getQty().compareTo(originalQty.subtract(returned)) > 0) {
                throw new ServiceException("退货数量超过可退数量");
            }
            BigDecimal remaining = item.getQty();
            for (PosSaleLine originalLine : originalLines) {
                if (!originalLine.getProductId().equals(item.getProductId()) || remaining.signum() <= 0) {
                    continue;
                }
                String key = batchKey(originalLine.getProductId(), originalLine.getBatchId());
                BigDecimal pool = AmountUtil.nvl(originalQtyByBatch.get(key))
                        .subtract(AmountUtil.nvl(returnedByBatch.get(key)));
                BigDecimal take = remaining.min(pool);
                if (take.signum() <= 0) {
                    continue;
                }
                allocations.add(new ReturnAllocation(originalLine, take));
                returnedByBatch.put(key, AmountUtil.nvl(returnedByBatch.get(key)).add(take));
                remaining = remaining.subtract(take);
            }
            if (remaining.signum() > 0) {
                throw new ServiceException("退货数量超过可退数量");
            }
        }
        if (allocations.isEmpty()) {
            throw new ServiceException("退货明细不能为空");
        }
        BigDecimal refundGross = allocations.stream()
                .map(allocation -> AmountUtil.amount(allocation.qty(), allocation.originalLine().getRetailPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        validateReturnPayments(body.getPayments(), refundGross);

        Date bizDate = body.getBizDate() == null ? startOfDay(new Date()) : body.getBizDate();
        PosSale sale = new PosSale();
        sale.setCompanyId(store.getCompanyId());
        sale.setStoreId(store.getId());
        sale.setShiftId(shift.getId());
        sale.setSaleNo(sequenceService.nextNo(store.getCompanyId(), ErpStatus.SequenceType.POS_SALE,
                "RT", DateUtil.format(bizDate, DateUtil.PURE_DATE_PATTERN)));
        sale.setClientSaleId(body.getClientSaleId());
        sale.setSaleType(ErpStatus.PosSaleType.RETURN);
        sale.setOriginalSaleId(original.getId());
        sale.setBizDate(bizDate);
        sale.setStatus(ErpStatus.PosSale.COMPLETED);
        sale.setGrossAmount(refundGross.negate());
        sale.setDiscountAmount(BigDecimal.ZERO);
        sale.setNetAmount(BigDecimal.ZERO);
        sale.setTaxAmount(BigDecimal.ZERO);
        sale.setCostAmount(BigDecimal.ZERO);
        sale.setOfflineFlag(offlineSync ? 1 : 0);
        sale.setSyncStatus(ErpStatus.SyncStatus.SYNCED);
        sale.setVersion(0);
        PosSale conflicted = insertSale(sale, store.getId(), body.getClientSaleId());
        if (conflicted != null) {
            return toPost(conflicted);
        }

        BigDecimal netAmount = BigDecimal.ZERO;
        BigDecimal taxAmount = BigDecimal.ZERO;
        BigDecimal costAmount = BigDecimal.ZERO;
        int lineNo = 1;
        for (ReturnAllocation allocation : allocations) {
            PosSaleLine originalLine = allocation.originalLine();
            BigDecimal gross = AmountUtil.amount(allocation.qty(), originalLine.getRetailPrice());
            BigDecimal net = AmountUtil.netFromGross(gross, originalLine.getTaxRate());
            BigDecimal tax = AmountUtil.taxFromGross(gross, originalLine.getTaxRate());
            BigDecimal cost = AmountUtil.amount(allocation.qty(), originalLine.getCostUnit());
            PosSaleLine line = new PosSaleLine();
            line.setSaleId(sale.getId());
            line.setLineNo(lineNo++);
            line.setProductId(originalLine.getProductId());
            line.setBatchId(originalLine.getBatchId());
            line.setQty(allocation.qty());
            line.setRetailPrice(originalLine.getRetailPrice());
            line.setNetAmount(net.negate());
            line.setTaxRate(originalLine.getTaxRate());
            line.setTaxAmount(tax.negate());
            line.setCostUnit(originalLine.getCostUnit());
            line.setCostAmount(cost.negate());
            lineMapper.insert(line);
            inventoryService.increase(store.getCompanyId(), warehouse.getId(), originalLine.getProductId(),
                    originalLine.getBatchId(), allocation.qty(), originalLine.getCostUnit(), cost,
                    ErpStatus.InventoryBizType.SALE_RETURN, sale.getId(), line.getId(), bizDate);
            netAmount = netAmount.add(net);
            taxAmount = taxAmount.add(tax);
            costAmount = costAmount.add(cost);
        }
        sale.setNetAmount(netAmount.negate());
        sale.setTaxAmount(taxAmount.negate());
        sale.setCostAmount(costAmount.negate());
        updateById(sale);
        saveReturnPayments(sale.getId(), body.getPayments());

        BigDecimal soldQty = AmountUtil.nvl(lineMapper.soldQty(original.getId()));
        BigDecimal returnedQty = AmountUtil.nvl(lineMapper.returnedQtyByOriginal(original.getId()));
        original.setStatus(returnedQty.compareTo(soldQty) >= 0
                ? ErpStatus.PosSale.RETURNED : ErpStatus.PosSale.PARTIALLY_RETURNED);
        original.setVersion((original.getVersion() == null ? 0 : original.getVersion()) + 1);
        updateById(original);
        auditLogService.record(sale.getCompanyId(), sale.getStoreId(), ErpStatus.AuditBizType.POS_SALE,
                sale.getId(), ErpStatus.AuditAction.CREATE, null, body);
        return toPost(sale);
    }

    @Override
    public IPage<PosSaleVO> pageList(PosSaleQuery query) {
        dataScopeService.applyStoreScope(query);
        PosSaleWrapper wrapper = PosSaleWrapper.build();
        return wrapper.pageVo(page(Page.create(query), wrapper.lambda(query)));
    }

    @Override
    public PosSaleVO detail(Long id) {
        PosSale sale = getById(id);
        if (sale == null) {
            throw new ServiceException("POS 销售单不存在");
        }
        dataScopeService.requireStore(sale.getStoreId());
        PosSaleVO vo = PosSaleWrapper.build().vo(sale);
        List<PosSaleLine> lines = lineMapper.listBySaleId(id);
        Map<Long, Product> products = productService.listByIds(lines.stream()
                        .map(PosSaleLine::getProductId)
                        .distinct()
                        .toList())
                .stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        vo.setLines(lines.stream().map(line -> {
            PosSaleVO.Line item = BeanUtil.copy(line, PosSaleVO.Line.class);
            Product product = products.get(line.getProductId());
            if (product != null) {
                item.setProductCode(product.getCode());
                item.setProductName(product.getName());
            }
            return item;
        }).toList());
        vo.setPayments(paymentMapper.listBySaleId(id)
                .stream()
                .map(payment -> BeanUtil.copy(payment, PosSaleVO.Payment.class))
                .toList());
        if (sale.getOriginalSaleId() != null) {
            PosSale original = getById(sale.getOriginalSaleId());
            if (original != null) {
                vo.setOriginalSaleNo(original.getSaleNo());
            }
        }
        return vo;
    }

    @Override
    public PosSale findByClientSaleId(Long storeId, String clientSaleId) {
        return getBaseMapper().selectByClientSaleId(clientSaleQuery(storeId, clientSaleId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordConflict(PosSaleDTO body) {
        dataScopeService.requireStore(body.getStoreId());
        PosSale existing = getBaseMapper().selectByClientSaleId(clientSaleQuery(body.getStoreId(), body.getClientSaleId()));
        if (existing != null) {
            return;
        }
        Store store = storeService.getById(body.getStoreId());
        if (store == null) {
            throw new ServiceException("门店不存在，无法登记离线冲突");
        }
        Date bizDate = body.getBizDate() == null ? startOfDay(new Date()) : body.getBizDate();
        PosSale sale = new PosSale();
        sale.setCompanyId(store.getCompanyId());
        sale.setStoreId(store.getId());
        sale.setShiftId(body.getShiftId());
        sale.setSaleNo(sequenceService.nextNo(store.getCompanyId(), ErpStatus.SequenceType.POS_SALE,
                "CF", DateUtil.format(bizDate, DateUtil.PURE_DATE_PATTERN)));
        sale.setClientSaleId(body.getClientSaleId());
        sale.setSaleType(ErpStatus.PosSaleType.SALE);
        sale.setBizDate(bizDate);
        sale.setStatus(ErpStatus.PosSale.CANCELLED);
        sale.setGrossAmount(BigDecimal.ZERO);
        sale.setDiscountAmount(BigDecimal.ZERO);
        sale.setNetAmount(BigDecimal.ZERO);
        sale.setTaxAmount(BigDecimal.ZERO);
        sale.setCostAmount(BigDecimal.ZERO);
        sale.setOfflineFlag(1);
        sale.setSyncStatus(ErpStatus.SyncStatus.CONFLICT);
        sale.setVersion(0);
        save(sale);
        auditLogService.record(sale.getCompanyId(), sale.getStoreId(), ErpStatus.AuditBizType.POS_SALE,
                sale.getId(), ErpStatus.AuditAction.CREATE, null, "离线销售同步冲突");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resolveConflict(Long id) {
        PosSale sale = getById(id);
        if (sale == null) {
            throw new ServiceException("POS 销售单不存在");
        }
        dataScopeService.requireStore(sale.getStoreId());
        if (!Integer.valueOf(ErpStatus.SyncStatus.CONFLICT).equals(sale.getSyncStatus())) {
            throw new ServiceException("仅离线同步冲突记录可以处理");
        }
        removeById(id);
        auditLogService.record(sale.getCompanyId(), sale.getStoreId(), ErpStatus.AuditBizType.POS_SALE,
                id, ErpStatus.AuditAction.CANCEL, null, "离线销售冲突已处理");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordPrint(Long id) {
        PosSale sale = getById(id);
        if (sale == null) {
            throw new ServiceException("POS 销售单不存在");
        }
        dataScopeService.requireStore(sale.getStoreId());
        auditLogService.record(sale.getCompanyId(), sale.getStoreId(), ErpStatus.AuditBizType.POS_SALE,
                id, ErpStatus.AuditAction.PRINT, null, "打印/重打小票：" + sale.getSaleNo());
    }

    /**
     * 为整张销售单解析库存批次分配。
     *
     * <p>商品、门店上架关系、库存余额和批次在进入明细循环前一次批量加载，避免按明细重复查库；
     * 批次商品按有效期升序执行 FEFO 分配；在线销售校验成交价与当前零售价一致，离线同步跳过该价格校验。
     */
    private List<Allocation> resolveSaleAllocations(Store store, Warehouse warehouse,
                                                    List<PosSaleDTO.Item> items, boolean offline) {
        List<Allocation> allocations = new ArrayList<>();
        Set<Long> productIds = items.stream()
                .map(PosSaleDTO.Item::getProductId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, Product> products = productIds.isEmpty() ? Map.of()
                : productService.listByIds(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        Date now = new Date();
        Map<Long, StoreProduct> storeProducts = productIds.isEmpty() ? Map.of()
                : storeProductService.list(Wrappers.<StoreProduct>lambdaQuery()
                        .eq(StoreProduct::getStoreId, store.getId())
                        .eq(StoreProduct::getStatus, 1)
                        .in(StoreProduct::getProductId, productIds)
                        .le(StoreProduct::getEffectiveStart, now)
                        .and(w -> w.isNull(StoreProduct::getEffectiveEnd)
                                .or().gt(StoreProduct::getEffectiveEnd, now)))
                .stream()
                .collect(Collectors.toMap(StoreProduct::getProductId, Function.identity(), (left, right) -> left));
        List<InventoryBalance> allBalances = inventoryService.listBalance(
                store.getCompanyId(), warehouse.getId(), null);
        Map<Long, List<InventoryBalance>> balancesByProduct = allBalances.stream()
                .filter(balance -> productIds.contains(balance.getProductId()))
                .collect(Collectors.groupingBy(InventoryBalance::getProductId));
        List<Long> batchIds = allBalances.stream()
                .map(InventoryBalance::getBatchId)
                .filter(batchId -> batchId != null && batchId > 0)
                .distinct()
                .toList();
        Map<Long, InventoryBatch> batchesById = batchIds.isEmpty() ? Map.of()
                : batchMapper.selectByIds(batchIds).stream()
                .collect(Collectors.toMap(InventoryBatch::getId, Function.identity()));
        for (PosSaleDTO.Item item : items) {
            Product product = products.get(item.getProductId());
            if (product == null || !Integer.valueOf(1).equals(product.getStatus())) {
                throw new ServiceException("商品不存在或已停用");
            }
            StoreProduct storeProduct = storeProducts.get(product.getId());
            if (storeProduct == null) {
                throw new ServiceException("商品[" + product.getCode() + "]未在门店上架");
            }
            BigDecimal retailPrice = storeProduct.getRetailPrice();
            if (item.getRetailPrice() != null) {
                if (!offline && item.getRetailPrice().compareTo(retailPrice) != 0) {
                    throw new ServiceException("商品[" + product.getCode() + "]价格已变更，请刷新后重试");
                }
            }
            List<InventoryBalance> balances = new ArrayList<>(
                    balancesByProduct.getOrDefault(product.getId(), List.of()));
            if (item.getBatchId() != null) {
                balances = balances.stream()
                        .filter(balance -> item.getBatchId().equals(balance.getBatchId()))
                        .toList();
            }
            if (Integer.valueOf(1).equals(product.getBatchManaged())) {
                balances = balances.stream()
                        .filter(balance -> balance.getBatchId() != null && balance.getBatchId() > 0)
                        .filter(balance -> {
                            InventoryBatch batch = batchesById.get(balance.getBatchId());
                            return batch != null && !isExpired(batch.getExpiryDate());
                        })
                        .sorted(Comparator.comparing(balance ->
                                batchesById.get(balance.getBatchId()).getExpiryDate(),
                                Comparator.nullsLast(Comparator.naturalOrder())))
                        .toList();
            } else {
                if (item.getBatchId() != null && item.getBatchId() != 0) {
                    throw new ServiceException("非批次商品不能指定批次");
                }
                balances = balances.stream()
                        .sorted(Comparator.comparing(InventoryBalance::getBatchId))
                        .toList();
            }
            BigDecimal remaining = item.getQty();
            for (InventoryBalance balance : balances) {
                if (remaining.signum() <= 0) {
                    break;
                }
                BigDecimal take = remaining.min(AmountUtil.nvl(balance.getQty()));
                if (take.signum() <= 0) {
                    continue;
                }
                BigDecimal gross = AmountUtil.amount(take, retailPrice);
                BigDecimal net = AmountUtil.netFromGross(gross, product.getTaxRate());
                allocations.add(new Allocation(product, balance, take, retailPrice,
                        net, gross.subtract(net)));
                remaining = remaining.subtract(take);
            }
            if (remaining.signum() > 0) {
                throw new ServiceException("商品[" + product.getCode() + "]库存不足");
            }
        }
        return allocations;
    }

    private void validatePayments(List<PosSaleDTO.Payment> payments, BigDecimal receivable, boolean refund) {
        BigDecimal total = BigDecimal.ZERO;
        for (PosSaleDTO.Payment payment : payments) {
            validatePaymentMethod(payment.getMethod());
            if (payment.getAmount() == null || payment.getAmount().signum() <= 0) {
                throw new ServiceException("支付金额必须大于0");
            }
            total = total.add(payment.getAmount());
        }
        if (total.compareTo(receivable) != 0) {
            throw new ServiceException(40909, (refund ? "退款金额" : "支付金额") + "与应收金额不一致");
        }
    }

    private void validateReturnPayments(List<PosReturnDTO.Payment> payments, BigDecimal refundable) {
        BigDecimal total = BigDecimal.ZERO;
        for (PosReturnDTO.Payment payment : payments) {
            validatePaymentMethod(payment.getMethod());
            if (payment.getAmount() == null || payment.getAmount().signum() <= 0) {
                throw new ServiceException("退款金额必须大于0");
            }
            total = total.add(payment.getAmount());
        }
        if (total.compareTo(refundable) != 0) {
            throw new ServiceException(40909, "退款金额与应收金额不一致");
        }
    }

    private void validatePaymentMethod(Integer method) {
        if (method == null || (method != ErpStatus.PaymentMethod.CASH
                && method != ErpStatus.PaymentMethod.WECHAT
                && method != ErpStatus.PaymentMethod.ALIPAY)) {
            throw new ServiceException("不支持的支付方式");
        }
        if (!configService.dictValueEnabled("ERP_PAYMENT_METHOD", String.valueOf(method))) {
            throw new ServiceException("支付方式已停用");
        }
    }

    private void savePayments(Long saleId, List<PosSaleDTO.Payment> payments, boolean refund) {
        for (PosSaleDTO.Payment payment : payments) {
            PosPayment entity = new PosPayment();
            entity.setSaleId(saleId);
            entity.setPaymentMethod(payment.getMethod());
            entity.setAmount(refund ? payment.getAmount().negate() : payment.getAmount());
            entity.setTransactionNo(payment.getTransactionNo());
            entity.setStatus(1);
            paymentMapper.insert(entity);
        }
    }

    private void saveReturnPayments(Long saleId, List<PosReturnDTO.Payment> payments) {
        for (PosReturnDTO.Payment payment : payments) {
            PosPayment entity = new PosPayment();
            entity.setSaleId(saleId);
            entity.setPaymentMethod(payment.getMethod());
            entity.setAmount(payment.getAmount().negate());
            entity.setTransactionNo(payment.getTransactionNo());
            entity.setStatus(1);
            paymentMapper.insert(entity);
        }
    }

    private PosShift requireOpenShift(Long shiftId, Long storeId, boolean offlineSync) {
        PosShift shift = shiftMapper.selectForUpdate(shiftId);
        if (shift == null || !storeId.equals(shift.getStoreId())) {
            throw new ServiceException(40908, "班次未开班或已关闭");
        }
        if (offlineSync) {
            if (shift.getStatus() != ErpStatus.PosShift.OPEN
                    && shift.getStatus() != ErpStatus.PosShift.CLOSED) {
                throw new ServiceException(40908, "离线销售所属班次已日结，不能同步");
            }
        } else {
            if (shift.getStatus() != ErpStatus.PosShift.OPEN) {
                throw new ServiceException(40908, "班次未开班或已关闭");
            }
            if (!Objects.equals(shift.getUserId(), AuthUtil.getUserId())) {
                throw new ServiceException(40908, "班次不属于当前收银员");
            }
        }
        return shift;
    }

    private void refreshClosedShiftCash(PosShift shift) {
        BigDecimal cashPayments = AmountUtil.nvl(paymentMapper.sumCashByShift(shift.getId()));
        BigDecimal expectedCash = AmountUtil.nvl(shift.getOpeningCash()).add(cashPayments);
        shift.setExpectedCash(expectedCash);
        shift.setCashDiff(AmountUtil.nvl(shift.getActualCash()).subtract(expectedCash));
        shiftMapper.updateById(shift);
    }

    private Store requireStore(Long storeId) {
        Store store = storeService.getById(storeId);
        if (store == null || !Integer.valueOf(1).equals(store.getStatus())) {
            throw new ServiceException("门店不存在或已停用");
        }
        return store;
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

    private PosSalePostVO toPost(PosSale sale) {
        PosSalePostVO vo = new PosSalePostVO();
        vo.setSaleId(sale.getId());
        vo.setSaleNo(sale.getSaleNo());
        vo.setStatus(sale.getStatus());
        vo.setSyncStatus(sale.getSyncStatus());
        vo.setGrossAmount(sale.getGrossAmount());
        vo.setNetAmount(sale.getNetAmount());
        vo.setTaxAmount(sale.getTaxAmount());
        vo.setCostAmount(sale.getCostAmount());
        return vo;
    }

    private boolean isExpired(Date expiryDate) {
        return expiryDate != null && expiryDate.toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate().isBefore(LocalDate.now());
    }

    private boolean isWithinWarnDays(PosStockVO row, LocalDate today) {
        if (row.getExpiryDate() == null) {
            return false;
        }
        int warnDays = row.getExpiryWarnDays() == null ? 0 : Math.max(row.getExpiryWarnDays(), 0);
        LocalDate expiry = row.getExpiryDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return !expiry.isAfter(today.plusDays(warnDays));
    }

    private Date startOfDay(Date date) {
        return Date.from(date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
                .atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private String trim(String value) {
        return ObjUtil.isEmpty(value) ? null : value.trim();
    }

    private String batchKey(Long productId, Long batchId) {
        return productId + ":" + (batchId == null ? 0L : batchId);
    }

    private PosSaleMapper.SaleQuery clientSaleQuery(Long storeId, String clientSaleId) {
        PosSaleMapper.SaleQuery query = new PosSaleMapper.SaleQuery();
        query.setStoreId(storeId);
        query.setClientSaleId(clientSaleId);
        return query;
    }

    private PosSale insertSale(PosSale sale, Long storeId, String clientSaleId) {
        sale.setId(IdWorker.getId());
        sale.setCreateUser(AuthUtil.getUserId());
        sale.setUpdateUser(AuthUtil.getUserId());
        if (getBaseMapper().insertIgnoreDuplicate(sale) > 0) {
            return null;
        }
        PosSale existing = getBaseMapper().selectByClientSaleId(clientSaleQuery(storeId, clientSaleId));
        if (existing == null) {
            throw new ServiceException("单据已存在，请勿重复提交");
        }
        return existing;
    }

    private PosSaleLineMapper.SaleLineQuery returnedBatchQuery(Long originalSaleId,
                                                               Long productId, Long batchId) {
        PosSaleLineMapper.SaleLineQuery query = new PosSaleLineMapper.SaleLineQuery();
        query.setOriginalSaleId(originalSaleId);
        query.setProductId(productId);
        query.setBatchId(batchId);
        return query;
    }

    private record Allocation(Product product, InventoryBalance balance, BigDecimal qty,
                              BigDecimal retailPrice, BigDecimal netAmount, BigDecimal taxAmount) {

        BigDecimal grossAmount() {
            return AmountUtil.amount(qty, retailPrice);
        }
    }

    private record ReturnAllocation(PosSaleLine originalLine, BigDecimal qty) {
    }
}

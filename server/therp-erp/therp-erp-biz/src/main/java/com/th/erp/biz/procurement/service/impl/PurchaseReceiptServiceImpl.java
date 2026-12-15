package com.th.erp.biz.procurement.service.impl;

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
import com.th.erp.api.masterdata.entity.Product;
import com.th.erp.api.masterdata.entity.Warehouse;
import com.th.erp.api.procurement.dto.PurchaseReceiptDTO;
import com.th.erp.api.procurement.dto.PurchaseReceiptReverseDTO;
import com.th.erp.api.procurement.dto.query.PurchaseReceiptQuery;
import com.th.erp.api.procurement.entity.PurchaseOrder;
import com.th.erp.api.procurement.entity.PurchaseOrderLine;
import com.th.erp.api.procurement.entity.PurchaseReceipt;
import com.th.erp.api.procurement.entity.PurchaseReceiptLine;
import com.th.erp.api.procurement.vo.PurchaseReceiptPostVO;
import com.th.erp.api.procurement.vo.PurchaseReceiptVO;
import com.th.erp.biz.common.util.AmountUtil;
import com.th.erp.biz.common.util.ExportUtil;
import com.th.erp.api.finance.entity.FinVoucher;
import com.th.erp.biz.finance.model.VoucherLineSpec;
import com.th.erp.biz.finance.service.VoucherService;
import com.th.erp.biz.inventory.service.InventoryService;
import com.th.erp.biz.masterdata.service.IProductService;
import com.th.erp.biz.masterdata.service.IWarehouseService;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.platform.service.ErpConfigService;
import com.th.erp.biz.platform.service.SequenceService;
import com.th.erp.biz.procurement.mapper.PurchaseOrderLineMapper;
import com.th.erp.biz.procurement.mapper.PurchaseOrderMapper;
import com.th.erp.biz.procurement.mapper.PurchaseReceiptLineMapper;
import com.th.erp.biz.procurement.mapper.PurchaseReceiptMapper;
import com.th.erp.biz.procurement.service.IPurchaseReceiptService;
import com.th.erp.biz.procurement.wrapper.PurchaseReceiptWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.io.IOException;
import java.util.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 采购收货服务实现
 */
@Service
@RequiredArgsConstructor
public class PurchaseReceiptServiceImpl extends ServiceImpl<PurchaseReceiptMapper, PurchaseReceipt>
        implements IPurchaseReceiptService {

    private final PurchaseReceiptLineMapper lineMapper;
    private final PurchaseOrderMapper orderMapper;
    private final PurchaseOrderLineMapper orderLineMapper;
    private final IWarehouseService warehouseService;
    private final IProductService productService;
    private final InventoryService inventoryService;
    private final VoucherService voucherService;
    private final SequenceService sequenceService;
    private final AuditLogService auditLogService;
    private final DataScopeService dataScopeService;
    private final ErpConfigService configService;

    @Override
    public IPage<PurchaseReceiptVO> pageList(PurchaseReceiptQuery query) {
        dataScopeService.applyCompanyScope(query);
        PurchaseReceiptWrapper wrapper = PurchaseReceiptWrapper.build();
        return wrapper.pageVo(page(Page.create(query), wrapper.lambda(query)));
    }

    @Override
    public void export(PurchaseReceiptQuery query, HttpServletResponse response) throws IOException {
        dataScopeService.applyCompanyScope(query);
        PurchaseReceiptWrapper wrapper = PurchaseReceiptWrapper.build();
        query.setSize(10_000);
        ExportUtil.exports("采购收货", wrapper.pageVo(page(Page.create(query), wrapper.lambda(query))).getRecords(),
                PurchaseReceiptVO.class, response);
    }

    @Override
    public PurchaseReceiptVO detail(Long id) {
        PurchaseReceipt receipt = getById(id);
        if (receipt == null) {
            throw new ServiceException("采购收货单不存在");
        }
        dataScopeService.requireCompany(receipt.getCompanyId());
        PurchaseReceiptVO vo = BeanUtil.copy(receipt, PurchaseReceiptVO.class);
        List<PurchaseReceiptLine> lines = lineMapper.listByReceiptId(id);
        vo.setLines(BeanUtil.copy(lines, PurchaseReceiptVO.Line.class));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PurchaseReceiptVO save(PurchaseReceiptDTO body) {
        dataScopeService.requireCompany(body.getCompanyId());
        PurchaseOrder order = orderMapper.selectById(body.getOrderId());
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        if (order.getStatus() != ErpStatus.PurchaseOrder.APPROVED
                && order.getStatus() != ErpStatus.PurchaseOrder.PARTIALLY_RECEIVED) {
            throw new ServiceException("采购订单状态不允许收货");
        }
        if (!body.getCompanyId().equals(order.getCompanyId())) {
            throw new ServiceException("采购订单不属于所选公司");
        }
        Warehouse warehouse = warehouseService.getById(order.getWarehouseId());
        if (warehouse == null) {
            throw new ServiceException("收货仓库不存在");
        }
        PurchaseReceipt receipt;
        if (ObjUtil.isEmpty(body.getId())) {
            receipt = new PurchaseReceipt();
            receipt.setCompanyId(order.getCompanyId());
            receipt.setOrderId(order.getId());
            receipt.setSupplierId(order.getSupplierId());
            receipt.setWarehouseId(order.getWarehouseId());
            receipt.setReceiptNo(sequenceService.nextNo(order.getCompanyId(),
                    ErpStatus.SequenceType.PURCHASE_RECEIPT, "PR",
                    DateUtil.format(body.getReceiptDate(), DateUtil.PURE_DATE_PATTERN)));
            receipt.setStatus(ErpStatus.PurchaseReceipt.DRAFT);
            receipt.setVersion(0);
            copyHeader(body, receipt);
            save(receipt);
        } else {
            receipt = getById(body.getId());
            if (receipt == null) {
                throw new ServiceException("采购收货单不存在");
            }
            if (receipt.getStatus() != ErpStatus.PurchaseReceipt.DRAFT) {
                throw new ServiceException("仅草稿收货单可以修改");
            }
            if (!receipt.getOrderId().equals(body.getOrderId())) {
                throw new ServiceException("收货单不允许变更采购订单");
            }
            copyHeader(body, receipt);
            receipt.setVersion((receipt.getVersion() == null ? 0 : receipt.getVersion()) + 1);
            updateById(receipt);
            lineMapper.deleteByReceiptId(receipt.getId());
        }
        int lineNo = 1;
        Set<Long> orderLineIds = new HashSet<>();
        BigDecimal tolerance = receiptTolerance();
        for (PurchaseReceiptDTO.Line line : body.getLines()) {
            PurchaseOrderLine orderLine = orderLineMapper.selectById(line.getOrderLineId());
            if (orderLine == null || !order.getId().equals(orderLine.getOrderId())) {
                throw new ServiceException("采购订单明细不存在");
            }
            if (!orderLineIds.add(orderLine.getId())) {
                throw new ServiceException("收货明细存在重复采购订单行");
            }
            if (!orderLine.getProductId().equals(line.getProductId())) {
                throw new ServiceException("收货商品与采购订单明细不一致");
            }
            BigDecimal remaining = AmountUtil.nvl(orderLine.getQty())
                    .subtract(AmountUtil.nvl(orderLine.getReceivedQty()));
            if (line.getQty().compareTo(remaining.add(tolerance)) > 0) {
                throw new ServiceException("收货数量超过订单未收数量");
            }
            Product product = productService.getById(line.getProductId());
            if (product == null) {
                throw new ServiceException("商品不存在");
            }
            if (Integer.valueOf(1).equals(product.getBatchManaged())) {
                if (line.getBatchNo() == null || line.getBatchNo().isBlank()
                        || line.getProductionDate() == null || line.getExpiryDate() == null) {
                    throw new ServiceException("批次商品必须录入批号、生产日期和到期日期");
                }
                if (line.getExpiryDate().before(line.getProductionDate())) {
                    throw new ServiceException("到期日期不得早于生产日期");
                }
            }
            if (isExpired(line.getExpiryDate())) {
                throw new ServiceException("过期商品禁止入库");
            }
            if (line.getAcceptanceResult() != null && line.getAcceptanceResult() != 1) {
                throw new ServiceException("验收不合格的商品不能保存为可入库收货明细");
            }
            PurchaseReceiptLine entity = new PurchaseReceiptLine();
            entity.setReceiptId(receipt.getId());
            entity.setLineNo(lineNo++);
            entity.setOrderLineId(orderLine.getId());
            entity.setProductId(orderLine.getProductId());
            entity.setQty(line.getQty());
            entity.setBatchNo(line.getBatchNo());
            entity.setProductionDate(line.getProductionDate());
            entity.setExpiryDate(line.getExpiryDate());
            entity.setAcceptanceResult(line.getAcceptanceResult() == null ? 1 : line.getAcceptanceResult());
            entity.setPrice(orderLine.getPrice());
            entity.setTaxRate(orderLine.getTaxRate());
            BigDecimal netAmount = AmountUtil.amount(line.getQty(), orderLine.getPrice());
            BigDecimal amount = AmountUtil.grossFromNet(netAmount, orderLine.getTaxRate());
            entity.setNetAmount(netAmount);
            entity.setAmount(amount);
            entity.setTaxAmount(amount.subtract(netAmount));
            lineMapper.insert(entity);
        }
        auditLogService.record(receipt.getCompanyId(), null, ErpStatus.AuditBizType.PURCHASE_RECEIPT,
                receipt.getId(), ObjUtil.isEmpty(body.getId()) ? ErpStatus.AuditAction.CREATE : ErpStatus.AuditAction.UPDATE,
                null, body);
        return detail(receipt.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PurchaseReceiptPostVO post(Long id) {
        PurchaseReceipt receipt = getBaseMapper().selectForUpdate(id);
        if (receipt == null) {
            throw new ServiceException("采购收货单不存在");
        }
        dataScopeService.requireCompany(receipt.getCompanyId());
        if (receipt.getStatus() == ErpStatus.PurchaseReceipt.POSTED) {
            return postedResult(receipt);
        }
        if (receipt.getStatus() != ErpStatus.PurchaseReceipt.DRAFT) {
            throw new ServiceException("仅草稿收货单可以过账");
        }
        PurchaseOrder order = orderMapper.selectForUpdate(receipt.getOrderId());
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        if (order.getStatus() != ErpStatus.PurchaseOrder.APPROVED
                && order.getStatus() != ErpStatus.PurchaseOrder.PARTIALLY_RECEIVED) {
            throw new ServiceException("采购订单状态不允许收货");
        }
        List<PurchaseReceiptLine> lines = lineMapper.listByReceiptId(id);
        if (lines.isEmpty()) {
            throw new ServiceException("收货明细不能为空");
        }
        List<Long> txnIds = new ArrayList<>();
        BigDecimal totalNet = BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;
        BigDecimal totalGross = BigDecimal.ZERO;
        BigDecimal tolerance = receiptTolerance();
        for (PurchaseReceiptLine line : lines) {
            if (line.getAcceptanceResult() == null || line.getAcceptanceResult() != 1) {
                throw new ServiceException("存在验收不合格的明细，不能入库过账");
            }
            if (isExpired(line.getExpiryDate())) {
                throw new ServiceException("过期商品禁止入库");
            }
            PurchaseOrderLine orderLine = orderLineMapper.selectById(line.getOrderLineId());
            if (orderLine == null) {
                throw new ServiceException("采购订单明细不存在");
            }
            BigDecimal remaining = AmountUtil.nvl(orderLine.getQty())
                    .subtract(AmountUtil.nvl(orderLine.getReceivedQty()));
            if (line.getQty().compareTo(remaining.add(tolerance)) > 0) {
                throw new ServiceException("收货数量超过订单未收数量");
            }
            InventoryBatch batch = inventoryService.getOrCreateBatch(receipt.getCompanyId(),
                    receipt.getWarehouseId(), line.getProductId(), line.getBatchNo(),
                    line.getProductionDate(), line.getExpiryDate());
            Long batchId = batch == null ? 0L : batch.getId();
            txnIds.add(inventoryService.increase(receipt.getCompanyId(), receipt.getWarehouseId(),
                    line.getProductId(), batchId, line.getQty(), line.getPrice(), line.getNetAmount(),
                    ErpStatus.InventoryBizType.PURCHASE_RECEIPT, receipt.getId(), line.getId(),
                    receipt.getReceiptDate()));
            orderLine.setReceivedQty(AmountUtil.nvl(orderLine.getReceivedQty()).add(line.getQty()));
            orderLineMapper.updateById(orderLine);
            totalNet = totalNet.add(AmountUtil.nvl(line.getNetAmount()));
            totalTax = totalTax.add(AmountUtil.nvl(line.getTaxAmount()));
            totalGross = totalGross.add(AmountUtil.nvl(line.getAmount()));
        }
        List<PurchaseOrderLine> allOrderLines = orderLineMapper.listByOrderId(order.getId());
        boolean completed = allOrderLines.stream().allMatch(line ->
                AmountUtil.nvl(line.getReceivedQty()).compareTo(AmountUtil.nvl(line.getQty())) >= 0);
        order.setStatus(completed ? ErpStatus.PurchaseOrder.COMPLETED : ErpStatus.PurchaseOrder.PARTIALLY_RECEIVED);
        order.setVersion((order.getVersion() == null ? 0 : order.getVersion()) + 1);
        orderMapper.updateById(order);
        List<VoucherLineSpec> voucherLines = new ArrayList<>();
        voucherLines.add(new VoucherLineSpec(voucherService.ruleAccount(receipt.getCompanyId(),
                ErpStatus.FinRuleBizType.PURCHASE, true, ErpStatus.AccountCode.INVENTORY).getId(), "采购入库",
                totalNet, BigDecimal.ZERO, null, null));
        if (totalTax.signum() > 0) {
            voucherLines.add(new VoucherLineSpec(voucherService.account(receipt.getCompanyId(),
                    ErpStatus.AccountCode.INPUT_TAX).getId(), "待认证进项税额",
                    totalTax, BigDecimal.ZERO, null, null));
        }
        voucherLines.add(new VoucherLineSpec(voucherService.ruleAccount(receipt.getCompanyId(),
                ErpStatus.FinRuleBizType.PURCHASE, false, ErpStatus.AccountCode.PAYABLE).getId(), "暂估应付",
                BigDecimal.ZERO, totalGross, null, null));
        String voucherNo = voucherService.generate(receipt.getCompanyId(), receipt.getReceiptDate(),
                ErpStatus.VoucherSource.PURCHASE_RECEIPT, receipt.getId(), voucherLines).getVoucherNo();
        receipt.setStatus(ErpStatus.PurchaseReceipt.POSTED);
        receipt.setPostedBy(AuthUtil.getUserId());
        receipt.setPostedAt(DateUtil.now());
        receipt.setVersion((receipt.getVersion() == null ? 0 : receipt.getVersion()) + 1);
        updateById(receipt);
        auditLogService.record(receipt.getCompanyId(), null, ErpStatus.AuditBizType.PURCHASE_RECEIPT,
                id, ErpStatus.AuditAction.POST, null, receipt);
        PurchaseReceiptPostVO result = new PurchaseReceiptPostVO();
        result.setReceiptId(receipt.getId());
        result.setReceiptNo(receipt.getReceiptNo());
        result.setStatus(receipt.getStatus());
        result.setInventoryTxnIds(txnIds);
        result.setVoucherNo(voucherNo);
        return result;
    }

    private PurchaseReceiptPostVO postedResult(PurchaseReceipt receipt) {
        PurchaseReceiptPostVO result = new PurchaseReceiptPostVO();
        result.setReceiptId(receipt.getId());
        result.setReceiptNo(receipt.getReceiptNo());
        result.setStatus(receipt.getStatus());
        result.setInventoryTxnIds(inventoryService.listTxnIds(
                ErpStatus.InventoryBizType.PURCHASE_RECEIPT, receipt.getId()));
        var voucher = voucherService.findBySource(ErpStatus.VoucherSource.PURCHASE_RECEIPT, receipt.getId());
        result.setVoucherNo(voucher == null ? null : voucher.getVoucherNo());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PurchaseReceiptVO cancel(Long id) {
        PurchaseReceipt receipt = getById(id);
        if (receipt == null) {
            throw new ServiceException("采购收货单不存在");
        }
        dataScopeService.requireCompany(receipt.getCompanyId());
        if (receipt.getStatus() != ErpStatus.PurchaseReceipt.DRAFT) {
            throw new ServiceException("仅草稿收货单可以取消，已过账收货单请走红冲");
        }
        receipt.setStatus(ErpStatus.PurchaseReceipt.CANCELLED);
        receipt.setVersion((receipt.getVersion() == null ? 0 : receipt.getVersion()) + 1);
        updateById(receipt);
        auditLogService.record(receipt.getCompanyId(), null, ErpStatus.AuditBizType.PURCHASE_RECEIPT,
                id, ErpStatus.AuditAction.CANCEL, null, receipt);
        return detail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PurchaseReceiptVO reverse(Long id, PurchaseReceiptReverseDTO body) {
        PurchaseReceipt receipt = getBaseMapper().selectForUpdate(id);
        if (receipt == null) {
            throw new ServiceException("采购收货单不存在");
        }
        dataScopeService.requireCompany(receipt.getCompanyId());
        if (receipt.getStatus() == ErpStatus.PurchaseReceipt.REVERSED) {
            return detail(id);
        }
        if (receipt.getStatus() != ErpStatus.PurchaseReceipt.POSTED) {
            throw new ServiceException("仅已过账收货单可以红冲");
        }
        PurchaseOrder order = orderMapper.selectForUpdate(receipt.getOrderId());
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        List<PurchaseReceiptLine> lines = lineMapper.listByReceiptId(id);
        if (lines.isEmpty()) {
            throw new ServiceException("收货明细不能为空");
        }
        Date postedAt = receipt.getPostedAt() == null
                ? receipt.getCreateTime() : receipt.getPostedAt();
        for (PurchaseReceiptLine line : lines) {
            InventoryBatch batch = inventoryService.findBatch(receipt.getWarehouseId(),
                    line.getProductId(), line.getBatchNo());
            Long batchId = batch == null ? 0L : batch.getId();
            if (inventoryService.hasOutboundAfter(receipt.getWarehouseId(), line.getProductId(),
                    batchId, postedAt)) {
                throw new ServiceException("商品[" + line.getProductId() + "]库存已被使用，不能红冲");
            }
            inventoryService.reverseIncrease(receipt.getCompanyId(), receipt.getWarehouseId(),
                    line.getProductId(), batchId, line.getQty(),
                    AmountUtil.nvl(line.getNetAmount()), receipt.getId(), line.getId(),
                    receipt.getReceiptDate());
            PurchaseOrderLine orderLine = orderLineMapper.selectById(line.getOrderLineId());
            if (orderLine != null) {
                orderLine.setReceivedQty(AmountUtil.nvl(orderLine.getReceivedQty())
                        .subtract(AmountUtil.nvl(line.getQty())).max(BigDecimal.ZERO));
                orderLineMapper.updateById(orderLine);
            }
        }
        List<PurchaseOrderLine> allOrderLines = orderLineMapper.listByOrderId(order.getId());
        boolean anyReceived = allOrderLines.stream()
                .anyMatch(line -> AmountUtil.nvl(line.getReceivedQty()).signum() > 0);
        boolean completed = allOrderLines.stream().allMatch(line ->
                AmountUtil.nvl(line.getReceivedQty()).compareTo(AmountUtil.nvl(line.getQty())) >= 0);
        order.setStatus(!anyReceived ? ErpStatus.PurchaseOrder.APPROVED
                : (completed ? ErpStatus.PurchaseOrder.COMPLETED : ErpStatus.PurchaseOrder.PARTIALLY_RECEIVED));
        order.setVersion((order.getVersion() == null ? 0 : order.getVersion()) + 1);
        orderMapper.updateById(order);
        FinVoucher voucher = voucherService.findBySource(
                ErpStatus.VoucherSource.PURCHASE_RECEIPT, receipt.getId());
        if (voucher != null && voucher.getStatus() == ErpStatus.Voucher.POSTED) {
            voucherService.reverse(voucher.getId(), body.getReason());
        } else if (voucher != null) {
            voucherService.cancelDraft(voucher.getId());
        }
        receipt.setStatus(ErpStatus.PurchaseReceipt.REVERSED);
        receipt.setVersion((receipt.getVersion() == null ? 0 : receipt.getVersion()) + 1);
        updateById(receipt);
        auditLogService.record(receipt.getCompanyId(), null, ErpStatus.AuditBizType.PURCHASE_RECEIPT,
                id, ErpStatus.AuditAction.REVERSE, null, body);
        return detail(id);
    }

    private void copyHeader(PurchaseReceiptDTO body, PurchaseReceipt receipt) {
        receipt.setReceiptDate(body.getReceiptDate());
        receipt.setRemark(body.getRemark());
    }

    private boolean isExpired(Date expiryDate) {
        return expiryDate != null && expiryDate.toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate().isBefore(LocalDate.now());
    }

    private BigDecimal receiptTolerance() {
        return configService.decimal("ERP_PURCHASE_RECEIPT_TOLERANCE", BigDecimal.ZERO).max(BigDecimal.ZERO);
    }
}

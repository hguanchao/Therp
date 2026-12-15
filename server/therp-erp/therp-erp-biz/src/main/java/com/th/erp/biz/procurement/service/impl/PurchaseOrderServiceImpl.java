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
import com.th.erp.api.masterdata.entity.Company;
import com.th.erp.api.masterdata.entity.Product;
import com.th.erp.api.masterdata.entity.Supplier;
import com.th.erp.api.masterdata.entity.Warehouse;
import com.th.erp.api.procurement.dto.PurchaseOrderDTO;
import com.th.erp.api.procurement.dto.query.PurchaseOrderQuery;
import com.th.erp.api.procurement.entity.PurchaseOrder;
import com.th.erp.api.procurement.entity.PurchaseOrderLine;
import com.th.erp.api.procurement.vo.PurchaseOrderVO;
import com.th.erp.biz.common.util.AmountUtil;
import com.th.erp.biz.common.util.ExportUtil;
import com.th.erp.biz.masterdata.service.ICompanyService;
import com.th.erp.biz.masterdata.service.IProductService;
import com.th.erp.biz.masterdata.service.ISupplierService;
import com.th.erp.biz.masterdata.service.IWarehouseService;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.biz.platform.service.SequenceService;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.procurement.mapper.PurchaseOrderLineMapper;
import com.th.erp.biz.procurement.mapper.PurchaseOrderMapper;
import com.th.erp.biz.procurement.service.IPurchaseOrderService;
import com.th.erp.biz.procurement.wrapper.PurchaseOrderWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 采购订单服务实现
 */
@Service
@RequiredArgsConstructor
public class PurchaseOrderServiceImpl extends ServiceImpl<PurchaseOrderMapper, PurchaseOrder>
        implements IPurchaseOrderService {

    private final PurchaseOrderLineMapper lineMapper;
    private final ICompanyService companyService;
    private final ISupplierService supplierService;
    private final IWarehouseService warehouseService;
    private final IProductService productService;
    private final SequenceService sequenceService;
    private final AuditLogService auditLogService;
    private final DataScopeService dataScopeService;

    @Override
    public IPage<PurchaseOrderVO> pageList(PurchaseOrderQuery query) {
        dataScopeService.applyCompanyScope(query);
        PurchaseOrderWrapper wrapper = PurchaseOrderWrapper.build();
        return wrapper.pageVo(page(Page.create(query), wrapper.lambda(query)));
    }

    @Override
    public void export(PurchaseOrderQuery query, HttpServletResponse response) throws IOException {
        dataScopeService.applyCompanyScope(query);
        PurchaseOrderWrapper wrapper = PurchaseOrderWrapper.build();
        query.setSize(10_000);
        ExportUtil.exports("采购订单", wrapper.pageVo(page(Page.create(query), wrapper.lambda(query))).getRecords(),
                PurchaseOrderVO.class, response);
    }

    @Override
    public PurchaseOrderVO detail(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        dataScopeService.requireCompany(order.getCompanyId());
        PurchaseOrderVO vo = BeanUtil.copy(order, PurchaseOrderVO.class);
        List<PurchaseOrderLine> lines = lineMapper.listByOrderId(id);
        vo.setLines(BeanUtil.copy(lines, PurchaseOrderVO.Line.class));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrderVO save(PurchaseOrderDTO body) {
        validateHeader(body);
        PurchaseOrder order;
        if (ObjUtil.isEmpty(body.getId())) {
            order = new PurchaseOrder();
            order.setCompanyId(body.getCompanyId());
            order.setOrderNo(sequenceService.nextNo(body.getCompanyId(),
                    ErpStatus.SequenceType.PURCHASE_ORDER, "PO",
                    DateUtil.format(body.getOrderDate(), DateUtil.PURE_DATE_PATTERN)));
            order.setStatus(ErpStatus.PurchaseOrder.DRAFT);
            order.setVersion(0);
            copyHeader(body, order);
            save(order);
        } else {
            order = getById(body.getId());
            if (order == null) {
                throw new ServiceException("采购订单不存在");
            }
            if (order.getStatus() != ErpStatus.PurchaseOrder.DRAFT) {
                throw new ServiceException("仅草稿采购订单可以修改");
            }
            copyHeader(body, order);
            order.setVersion((order.getVersion() == null ? 0 : order.getVersion()) + 1);
            updateById(order);
            lineMapper.deleteByOrderId(order.getId());
        }
        int lineNo = 1;
        for (PurchaseOrderDTO.Line line : body.getLines()) {
            PurchaseOrderLine entity = new PurchaseOrderLine();
            entity.setOrderId(order.getId());
            entity.setLineNo(lineNo++);
            entity.setProductId(line.getProductId());
            entity.setQty(line.getQty());
            entity.setReceivedQty(BigDecimal.ZERO);
            entity.setPrice(line.getPrice());
            entity.setTaxRate(line.getTaxRate());
            BigDecimal netAmount = AmountUtil.amount(line.getQty(), line.getPrice());
            BigDecimal amount = AmountUtil.grossFromNet(netAmount, line.getTaxRate());
            entity.setNetAmount(netAmount);
            entity.setAmount(amount);
            entity.setTaxAmount(amount.subtract(netAmount));
            lineMapper.insert(entity);
        }
        auditLogService.record(order.getCompanyId(), null, ErpStatus.AuditBizType.PURCHASE_ORDER,
                order.getId(), ObjUtil.isEmpty(body.getId()) ? ErpStatus.AuditAction.CREATE : ErpStatus.AuditAction.UPDATE,
                null, body);
        return detail(order.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrderVO submit(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        dataScopeService.requireCompany(order.getCompanyId());
        if (order.getStatus() != ErpStatus.PurchaseOrder.DRAFT) {
            throw new ServiceException("仅草稿采购订单可以提交");
        }
        order.setStatus(ErpStatus.PurchaseOrder.SUBMITTED);
        order.setSubmittedBy(AuthUtil.getUserId());
        order.setSubmittedAt(DateUtil.now());
        order.setVersion((order.getVersion() == null ? 0 : order.getVersion()) + 1);
        updateById(order);
        auditLogService.record(order.getCompanyId(), null, ErpStatus.AuditBizType.PURCHASE_ORDER,
                id, ErpStatus.AuditAction.SUBMIT, null, order);
        return detail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrderVO approve(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        dataScopeService.requireCompany(order.getCompanyId());
        if (order.getStatus() != ErpStatus.PurchaseOrder.SUBMITTED) {
            throw new ServiceException("仅已提交采购订单可以审批");
        }
        order.setStatus(ErpStatus.PurchaseOrder.APPROVED);
        order.setApprovedBy(AuthUtil.getUserId());
        order.setApprovedAt(DateUtil.now());
        order.setVersion((order.getVersion() == null ? 0 : order.getVersion()) + 1);
        updateById(order);
        auditLogService.record(order.getCompanyId(), null, ErpStatus.AuditBizType.PURCHASE_ORDER,
                id, ErpStatus.AuditAction.APPROVE, null, order);
        return detail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrderVO cancel(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        dataScopeService.requireCompany(order.getCompanyId());
        if (order.getStatus() != ErpStatus.PurchaseOrder.DRAFT
                && order.getStatus() != ErpStatus.PurchaseOrder.APPROVED) {
            throw new ServiceException("当前采购订单状态不允许作废");
        }
        long received = lineMapper.listByOrderId(id)
                .stream()
                .map(PurchaseOrderLine::getReceivedQty)
                .map(AmountUtil::nvl)
                .filter(qty -> qty.signum() > 0)
                .count();
        if (received > 0) {
            throw new ServiceException("已收货采购订单不能作废");
        }
        order.setStatus(ErpStatus.PurchaseOrder.CANCELLED);
        order.setVersion((order.getVersion() == null ? 0 : order.getVersion()) + 1);
        updateById(order);
        auditLogService.record(order.getCompanyId(), null, ErpStatus.AuditBizType.PURCHASE_ORDER,
                id, ErpStatus.AuditAction.CANCEL, null, order);
        return detail(id);
    }

    private void validateHeader(PurchaseOrderDTO body) {
        dataScopeService.requireCompany(body.getCompanyId());
        Company company = companyService.getById(body.getCompanyId());
        if (company == null || !Integer.valueOf(1).equals(company.getStatus())) {
            throw new ServiceException("所属公司不存在或已停用");
        }
        Supplier supplier = supplierService.getById(body.getSupplierId());
        if (supplier == null || !Integer.valueOf(1).equals(supplier.getStatus())) {
            throw new ServiceException("供应商不存在或已停用");
        }
        if (supplier.getQualificationExpiryDate() != null
                && supplier.getQualificationExpiryDate().before(DateUtil.now())) {
            throw new ServiceException("供应商资质已过期，不能新建采购订单");
        }
        Warehouse warehouse = warehouseService.getById(body.getWarehouseId());
        if (warehouse == null || !Integer.valueOf(1).equals(warehouse.getStatus())) {
            throw new ServiceException("收货仓库不存在或已停用");
        }
        if (!body.getCompanyId().equals(warehouse.getCompanyId())) {
            throw new ServiceException("收货仓库不属于所选公司");
        }
        if (!Integer.valueOf(ErpStatus.WarehouseType.DISTRIBUTION).equals(warehouse.getWarehouseType())) {
            throw new ServiceException("采购订单必须选择配送仓");
        }
        if (body.getExpectedDate() != null && body.getExpectedDate().before(body.getOrderDate())) {
            throw new ServiceException("预计到货日期不能早于订单日期");
        }
        Set<Long> productIds = new HashSet<>();
        for (PurchaseOrderDTO.Line line : body.getLines()) {
            Product product = productService.getById(line.getProductId());
            if (product == null || !Integer.valueOf(1).equals(product.getStatus())) {
                throw new ServiceException("商品不存在或已停用");
            }
            if (!productIds.add(line.getProductId())) {
                throw new ServiceException("采购订单明细存在重复商品");
            }
        }
    }

    private void copyHeader(PurchaseOrderDTO body, PurchaseOrder order) {
        order.setCompanyId(body.getCompanyId());
        order.setSupplierId(body.getSupplierId());
        order.setWarehouseId(body.getWarehouseId());
        order.setOrderDate(body.getOrderDate());
        order.setExpectedDate(body.getExpectedDate());
        order.setRemark(body.getRemark());
    }
}

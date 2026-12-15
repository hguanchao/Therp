package com.th.erp.biz.inventory.service.impl;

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
import com.th.erp.api.inventory.dto.InventoryAdjustDTO;
import com.th.erp.api.inventory.dto.query.InventoryAdjustQuery;
import com.th.erp.api.inventory.entity.InventoryAdjust;
import com.th.erp.api.inventory.entity.InventoryAdjustLine;
import com.th.erp.api.inventory.entity.InventoryBalance;
import com.th.erp.api.inventory.entity.InventoryBatch;
import com.th.erp.api.inventory.vo.InventoryAdjustVO;
import com.th.erp.api.inventory.vo.InventoryStockVO;
import com.th.erp.api.masterdata.entity.Product;
import com.th.erp.api.masterdata.entity.Warehouse;
import com.th.erp.biz.common.util.AmountUtil;
import com.th.erp.biz.inventory.mapper.InventoryAdjustLineMapper;
import com.th.erp.biz.inventory.mapper.InventoryAdjustMapper;
import com.th.erp.biz.inventory.service.IInventoryAdjustService;
import com.th.erp.biz.inventory.service.InventoryService;
import com.th.erp.biz.masterdata.service.IProductService;
import com.th.erp.biz.masterdata.service.IWarehouseService;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.platform.service.SequenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 库存调整服务实现
 */
@Service
@RequiredArgsConstructor
public class InventoryAdjustServiceImpl extends ServiceImpl<InventoryAdjustMapper, InventoryAdjust>
        implements IInventoryAdjustService {

    private final InventoryAdjustLineMapper lineMapper;
    private final InventoryService inventoryService;
    private final IProductService productService;
    private final IWarehouseService warehouseService;
    private final SequenceService sequenceService;
    private final AuditLogService auditLogService;
    private final DataScopeService dataScopeService;

    @Override
    public IPage<InventoryAdjustVO> pageList(InventoryAdjustQuery query) {
        dataScopeService.applyCompanyScope(query);
        return getBaseMapper().selectPageList(Page.create(query), query);
    }

    @Override
    public InventoryAdjustVO detail(Long id) {
        InventoryAdjust adjust = getById(id);
        if (adjust == null) {
            throw new ServiceException("库存调整单不存在");
        }
        dataScopeService.requireCompany(adjust.getCompanyId());
        return toDetailVo(adjust);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InventoryAdjustVO save(InventoryAdjustDTO body) {
        dataScopeService.requireCompany(body.getCompanyId());
        if (!isValidType(body.getAdjustType())) {
            throw new ServiceException("调整类型不正确");
        }
        InventoryAdjust adjust;
        boolean isCreate = ObjUtil.isEmpty(body.getId());
        if (isCreate) {
            adjust = new InventoryAdjust();
            adjust.setCompanyId(body.getCompanyId());
            adjust.setAdjustNo(sequenceService.nextNo(body.getCompanyId(),
                    ErpStatus.SequenceType.INVENTORY_ADJUST, "IA",
                    DateUtil.format(body.getAdjustDate(), DateUtil.PURE_DATE_PATTERN)));
            adjust.setStatus(ErpStatus.InventoryAdjust.DRAFT);
            adjust.setVersion(0);
        } else {
            adjust = getById(body.getId());
            if (adjust == null) {
                throw new ServiceException("库存调整单不存在");
            }
            if (adjust.getStatus() != ErpStatus.InventoryAdjust.DRAFT) {
                throw new ServiceException("仅草稿库存调整单可以修改");
            }
            if (!adjust.getCompanyId().equals(body.getCompanyId())) {
                throw new ServiceException("库存调整单不允许变更所属公司");
            }
        }
        Warehouse warehouse = requireWarehouse(body.getCompanyId(), body.getWarehouseId());
        adjust.setWarehouseId(warehouse.getId());
        adjust.setAdjustType(body.getAdjustType());
        adjust.setAdjustDate(body.getAdjustDate());
        adjust.setReason(body.getReason());
        if (isCreate) {
            save(adjust);
        } else {
            adjust.setVersion((adjust.getVersion() == null ? 0 : adjust.getVersion()) + 1);
            updateById(adjust);
            lineMapper.delete(Wrappers.<InventoryAdjustLine>lambdaQuery()
                    .eq(InventoryAdjustLine::getAdjustId, adjust.getId()));
        }
        int lineNo = 1;
        Set<String> lineKeys = new HashSet<>();
        for (InventoryAdjustDTO.Line line : body.getLines()) {
            Product product = productService.getById(line.getProductId());
            if (product == null || !Integer.valueOf(1).equals(product.getStatus())) {
                throw new ServiceException("商品不存在或已停用");
            }
            Long batchId = normalizeBatchId(warehouse, product, line.getBatchId());
            if (!lineKeys.add(product.getId() + ":" + batchId)) {
                throw new ServiceException("调整明细存在重复商品批次");
            }
            InventoryAdjustLine entity = new InventoryAdjustLine();
            entity.setAdjustId(adjust.getId());
            entity.setLineNo(lineNo++);
            entity.setProductId(product.getId());
            entity.setBatchId(batchId);
            entity.setQty(line.getQty());
            entity.setUnitCost(AmountUtil.nvl(line.getUnitCost()));
            entity.setAmount(AmountUtil.amount(line.getQty(), AmountUtil.nvl(line.getUnitCost())));
            entity.setReason(line.getReason());
            lineMapper.insert(entity);
        }
        audit(adjust, isCreate ? ErpStatus.AuditAction.CREATE : ErpStatus.AuditAction.UPDATE, body);
        return toDetailVo(adjust);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InventoryAdjustVO post(Long id) {
        InventoryAdjust adjust = getBaseMapper().selectForUpdate(id);
        if (adjust == null) {
            throw new ServiceException("库存调整单不存在");
        }
        dataScopeService.requireCompany(adjust.getCompanyId());
        if (adjust.getStatus() == ErpStatus.InventoryAdjust.POSTED) {
            return toDetailVo(adjust);
        }
        if (adjust.getStatus() != ErpStatus.InventoryAdjust.DRAFT) {
            throw new ServiceException("当前库存调整单状态不允许过账");
        }
        if (!isValidType(adjust.getAdjustType())) {
            throw new ServiceException("调整类型不正确");
        }
        Warehouse warehouse = requireWarehouse(adjust.getCompanyId(), adjust.getWarehouseId());
        List<InventoryAdjustLine> lines = listLines(adjust.getId());
        if (lines.isEmpty()) {
            throw new ServiceException("调整明细不能为空");
        }
        boolean gain = Integer.valueOf(ErpStatus.InventoryAdjustType.GAIN).equals(adjust.getAdjustType());
        for (InventoryAdjustLine line : lines) {
            Product product = productService.getById(line.getProductId());
            if (product == null || !Integer.valueOf(1).equals(product.getStatus())) {
                throw new ServiceException("商品不存在或已停用");
            }
            Long batchId = normalizeBatchId(warehouse, product, line.getBatchId());
            if (gain) {
                BigDecimal unitCost = AmountUtil.nvl(line.getUnitCost());
                if (unitCost.signum() <= 0) {
                    unitCost = currentUnitCost(adjust, line.getProductId(), batchId);
                }
                BigDecimal amount = AmountUtil.amount(line.getQty(), unitCost);
                inventoryService.increase(adjust.getCompanyId(), adjust.getWarehouseId(),
                        line.getProductId(), batchId, line.getQty(), unitCost, amount,
                        ErpStatus.InventoryBizType.ADJUST_IN, adjust.getId(), line.getId(),
                        adjust.getAdjustDate());
                line.setUnitCost(unitCost);
                line.setAmount(amount);
            } else {
                InventoryService.DecreaseResult result = inventoryService.decrease(
                        adjust.getCompanyId(), adjust.getWarehouseId(), line.getProductId(), batchId,
                        line.getQty(), ErpStatus.InventoryBizType.ADJUST_OUT, adjust.getId(), line.getId(),
                        adjust.getAdjustDate());
                line.setUnitCost(result.unitCost());
                line.setAmount(result.amount());
            }
            lineMapper.updateById(line);
        }
        adjust.setStatus(ErpStatus.InventoryAdjust.POSTED);
        adjust.setPostedBy(AuthUtil.getUserId());
        adjust.setPostedAt(DateUtil.now());
        adjust.setVersion((adjust.getVersion() == null ? 0 : adjust.getVersion()) + 1);
        updateById(adjust);
        audit(adjust, ErpStatus.AuditAction.POST, adjust);
        return toDetailVo(adjust);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InventoryAdjustVO cancel(Long id) {
        InventoryAdjust adjust = getBaseMapper().selectForUpdate(id);
        if (adjust == null) {
            throw new ServiceException("库存调整单不存在");
        }
        dataScopeService.requireCompany(adjust.getCompanyId());
        if (adjust.getStatus() == ErpStatus.InventoryAdjust.CANCELLED) {
            return toDetailVo(adjust);
        }
        if (adjust.getStatus() != ErpStatus.InventoryAdjust.DRAFT) {
            throw new ServiceException("仅草稿库存调整单可以取消");
        }
        adjust.setStatus(ErpStatus.InventoryAdjust.CANCELLED);
        adjust.setVersion((adjust.getVersion() == null ? 0 : adjust.getVersion()) + 1);
        updateById(adjust);
        audit(adjust, ErpStatus.AuditAction.CANCEL, adjust);
        return toDetailVo(adjust);
    }

    /**
     * 按仓库批量查询库存批次。
     *
     * <p>指定 productIds 时供调整单或补货出库一次回填多个商品，避免前端逐行请求；未指定时返回仓库全部库存。
     */
    @Override
    public List<InventoryStockVO> stock(Long warehouseId, List<Long> productIds) {
        Warehouse warehouse = warehouseService.getById(warehouseId);
        if (warehouse == null || !Integer.valueOf(1).equals(warehouse.getStatus())) {
            throw new ServiceException("仓库不存在或已停用");
        }
        dataScopeService.requireCompany(warehouse.getCompanyId());
        List<InventoryBalance> balances = inventoryService.listBalance(
                warehouse.getCompanyId(), warehouseId, null);
        if (productIds != null && !productIds.isEmpty()) {
            Set<Long> allowedProductIds = new HashSet<>(productIds);
            balances = balances.stream()
                    .filter(balance -> allowedProductIds.contains(balance.getProductId()))
                    .toList();
        }
        Set<Long> balanceProductIds = balances.stream().map(InventoryBalance::getProductId)
                .filter(ObjUtil::isNotEmpty).collect(Collectors.toSet());
        Map<Long, Product> products = balanceProductIds.isEmpty() ? Map.of()
                : productService.listByIds(balanceProductIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        return balances.stream().map(balance -> {
            InventoryStockVO vo = new InventoryStockVO();
            vo.setWarehouseId(warehouseId);
            vo.setProductId(balance.getProductId());
            Product product = products.get(balance.getProductId());
            if (product != null) {
                vo.setProductCode(product.getCode());
                vo.setProductName(product.getName());
                vo.setBatchManaged(product.getBatchManaged());
            }
            vo.setBatchId(balance.getBatchId());
            InventoryBatch batch = inventoryService.getBatch(balance.getBatchId());
            if (batch != null) {
                vo.setBatchNo(batch.getBatchNo());
                vo.setProductionDate(batch.getProductionDate());
                vo.setExpiryDate(batch.getExpiryDate());
            }
            vo.setQty(balance.getQty());
            vo.setUnitCost(balance.getUnitCost());
            return vo;
        }).toList();
    }

    private Warehouse requireWarehouse(Long companyId, Long warehouseId) {
        Warehouse warehouse = warehouseService.getById(warehouseId);
        if (warehouse == null || !Integer.valueOf(1).equals(warehouse.getStatus())) {
            throw new ServiceException("仓库不存在或已停用");
        }
        if (!companyId.equals(warehouse.getCompanyId())) {
            throw new ServiceException("仓库不属于所选公司");
        }
        dataScopeService.requireCompany(companyId);
        return warehouse;
    }

    private Long normalizeBatchId(Warehouse warehouse, Product product, Long batchId) {
        if (!Integer.valueOf(1).equals(product.getBatchManaged())) {
            return 0L;
        }
        if (batchId == null || batchId <= 0) {
            throw new ServiceException("批次商品必须选择库存批次");
        }
        InventoryBatch batch = inventoryService.getBatch(batchId);
        if (batch == null || !warehouse.getId().equals(batch.getWarehouseId())
                || !product.getId().equals(batch.getProductId())) {
            throw new ServiceException("库存批次不属于所选仓库商品");
        }
        return batchId;
    }

    private BigDecimal currentUnitCost(InventoryAdjust adjust, Long productId, Long batchId) {
        return inventoryService.listBalance(adjust.getCompanyId(), adjust.getWarehouseId(),
                        productId).stream()
                .filter(balance -> batchId.equals(balance.getBatchId()))
                .map(InventoryBalance::getUnitCost)
                .map(AmountUtil::nvl)
                .findFirst()
                .orElse(BigDecimal.ZERO);
    }

    private boolean isValidType(Integer type) {
        return Integer.valueOf(ErpStatus.InventoryAdjustType.GAIN).equals(type)
                || Integer.valueOf(ErpStatus.InventoryAdjustType.LOSS).equals(type)
                || Integer.valueOf(ErpStatus.InventoryAdjustType.DAMAGE).equals(type);
    }

    private List<InventoryAdjustLine> listLines(Long adjustId) {
        return lineMapper.selectList(Wrappers.<InventoryAdjustLine>lambdaQuery()
                .eq(InventoryAdjustLine::getAdjustId, adjustId)
                .orderByAsc(InventoryAdjustLine::getLineNo));
    }

    private InventoryAdjustVO toVo(InventoryAdjust adjust) {
        InventoryAdjustVO vo = BeanUtil.copy(adjust, InventoryAdjustVO.class);
        Warehouse warehouse = warehouseService.getById(adjust.getWarehouseId());
        vo.setWarehouseName(warehouse == null ? null : warehouse.getName());
        return vo;
    }

    private InventoryAdjustVO toDetailVo(InventoryAdjust adjust) {
        InventoryAdjustVO vo = toVo(adjust);
        List<InventoryAdjustLine> lines = listLines(adjust.getId());
        Map<Long, Product> products = lines.isEmpty() ? Map.of()
                : productService.listByIds(lines.stream().map(InventoryAdjustLine::getProductId)
                .distinct().toList()).stream().collect(Collectors.toMap(Product::getId, Function.identity()));
        vo.setLines(lines.stream().map(line -> {
            InventoryAdjustVO.Line item = BeanUtil.copy(line, InventoryAdjustVO.Line.class);
            Product product = products.get(line.getProductId());
            if (product != null) {
                item.setProductCode(product.getCode());
                item.setProductName(product.getName());
            }
            InventoryBatch batch = inventoryService.getBatch(line.getBatchId());
            if (batch != null) {
                item.setBatchNo(batch.getBatchNo());
            }
            return item;
        }).toList());
        return vo;
    }

    private void audit(InventoryAdjust adjust, int action, Object detail) {
        auditLogService.record(adjust.getCompanyId(), null, ErpStatus.AuditBizType.INVENTORY_ADJUST,
                adjust.getId(), action, null, detail);
    }
}

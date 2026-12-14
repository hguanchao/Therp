package com.th.erp.biz.masterdata.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.constant.IntConst;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.jdbc.base.ServiceImpl;
import com.th.common.jdbc.provider.Page;
import com.th.erp.api.masterdata.dto.WarehouseDTO;
import com.th.erp.api.masterdata.dto.query.WarehouseQuery;
import com.th.erp.api.masterdata.entity.Store;
import com.th.erp.api.masterdata.entity.Warehouse;
import com.th.erp.api.procurement.entity.PurchaseOrder;
import com.th.erp.api.procurement.entity.PurchaseReceipt;
import com.th.erp.api.replenishment.entity.InventoryTransfer;
import com.th.erp.api.masterdata.vo.WarehouseVO;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.biz.inventory.mapper.InventoryBalanceMapper;
import com.th.erp.biz.masterdata.mapper.WarehouseMapper;
import com.th.erp.biz.procurement.mapper.PurchaseOrderMapper;
import com.th.erp.biz.procurement.mapper.PurchaseReceiptMapper;
import com.th.erp.biz.replenishment.mapper.InventoryTransferMapper;
import com.th.erp.biz.masterdata.service.ICompanyService;
import com.th.erp.biz.masterdata.service.IStoreService;
import com.th.erp.biz.masterdata.service.IWarehouseService;
import com.th.erp.biz.masterdata.wrapper.WarehouseWrapper;
import com.th.erp.biz.platform.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 仓库管理服务实现
 */
@Service
@RequiredArgsConstructor
public class WarehouseServiceImpl extends ServiceImpl<WarehouseMapper, Warehouse> implements IWarehouseService {

    private final ICompanyService companyService;
    private final IStoreService storeService;
    private final AuditLogService auditLogService;
    private final InventoryBalanceMapper inventoryBalanceMapper;
    private final PurchaseOrderMapper purchaseOrderMapper;
    private final PurchaseReceiptMapper purchaseReceiptMapper;
    private final InventoryTransferMapper inventoryTransferMapper;

    @Override
    @Cacheable(cacheNames = "erp:masterdata:warehouse:page", key = "T(com.th.common.security.utils.AuthUtil).getUserId() + ':' + #body.toString()")
    public IPage<WarehouseVO> pageList(WarehouseQuery body) {
        WarehouseWrapper wrapper = WarehouseWrapper.build();
        IPage<Warehouse> pages = page(Page.create(body), wrapper.lambda(body));
        return wrapper.pageVo(pages);
    }

    @Override
    @CacheEvict(cacheNames = "erp:masterdata:warehouse:page", allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    public boolean save(WarehouseDTO body) {
        if (companyService.getById(body.getCompanyId()) == null) {
            throw new ServiceException("所属公司不存在");
        }
        if (body.getWarehouseType() == null) {
            throw new ServiceException("仓库类型不能为空");
        }
        if (body.getWarehouseType() == ErpStatus.WarehouseType.STORE) {
            if (body.getStoreId() == null) {
                throw new ServiceException("门店仓必须绑定门店");
            }
            Store store = storeService.getById(body.getStoreId());
            if (store == null || !body.getCompanyId().equals(store.getCompanyId())) {
                throw new ServiceException("门店不存在或不属于所选公司");
            }
            long storeWarehouseCount = count(Wrappers.<Warehouse>lambdaQuery()
                    .eq(Warehouse::getStoreId, body.getStoreId())
                    .eq(Warehouse::getWarehouseType, ErpStatus.WarehouseType.STORE)
                    .ne(ObjUtil.isNotEmpty(body.getId()), Warehouse::getId, body.getId()));
            if (storeWarehouseCount > IntConst.ZERO) {
                throw new ServiceException("一个门店只能绑定一个门店仓");
            }
        } else if (body.getWarehouseType() == ErpStatus.WarehouseType.DISTRIBUTION) {
            body.setStoreId(null);
        } else {
            throw new ServiceException("仓库类型不正确");
        }
        Warehouse warehouse = BeanUtil.copy(body, Warehouse.class);
        long count = count(Wrappers.<Warehouse>lambdaQuery()
                .eq(Warehouse::getCompanyId, warehouse.getCompanyId())
                .eq(Warehouse::getCode, warehouse.getCode())
                .ne(ObjUtil.isNotEmpty(warehouse.getId()), Warehouse::getId, warehouse.getId()));
        if (count > IntConst.ZERO) {
            throw new ServiceException("仓库编码[" + warehouse.getCode() + "]已存在");
        }
        boolean success = saveOrUpdate(warehouse);
        if (success) {
            auditLogService.record(warehouse.getCompanyId(), warehouse.getStoreId(),
                    ErpStatus.AuditBizType.WAREHOUSE, warehouse.getId(),
                    ObjUtil.isEmpty(body.getId()) ? ErpStatus.AuditAction.CREATE
                            : ErpStatus.AuditAction.UPDATE, null, body);
        }
        return success;
    }

    @Override
    @CacheEvict(cacheNames = "erp:masterdata:warehouse:page", allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    public boolean deleted(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            throw new ServiceException("请选择要删除的仓库");
        }
        for (Long id : ids) {
            if (inventoryBalanceMapper.countByWarehouseId(id) > IntConst.ZERO) {
                throw new ServiceException("仓库存在库存记录，不能删除");
            }
            if (purchaseOrderMapper.selectCount(Wrappers.<PurchaseOrder>lambdaQuery()
                    .eq(PurchaseOrder::getWarehouseId, id)) > IntConst.ZERO) {
                throw new ServiceException("仓库已被采购订单使用，不能删除");
            }
            if (purchaseReceiptMapper.selectCount(Wrappers.<PurchaseReceipt>lambdaQuery()
                    .eq(PurchaseReceipt::getWarehouseId, id)) > IntConst.ZERO) {
                throw new ServiceException("仓库已被采购收货使用，不能删除");
            }
            if (inventoryTransferMapper.selectCount(Wrappers.<InventoryTransfer>lambdaQuery()
                    .eq(InventoryTransfer::getFromWarehouseId, id)) > IntConst.ZERO) {
                throw new ServiceException("仓库已被调拨单据使用，不能删除");
            }
            if (inventoryTransferMapper.selectCount(Wrappers.<InventoryTransfer>lambdaQuery()
                    .eq(InventoryTransfer::getToWarehouseId, id)) > IntConst.ZERO) {
                throw new ServiceException("仓库已被调拨单据使用，不能删除");
            }
        }
        boolean success = removeByIds(ids);
        if (success) {
            for (Long id : ids) {
                auditLogService.record(null, null, ErpStatus.AuditBizType.WAREHOUSE, id,
                        ErpStatus.AuditAction.DELETE, null, null);
            }
        }
        return success;
    }
}

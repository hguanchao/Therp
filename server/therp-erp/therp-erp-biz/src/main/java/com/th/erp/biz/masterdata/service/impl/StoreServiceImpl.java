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
import com.th.erp.api.masterdata.dto.StoreDTO;
import com.th.erp.api.masterdata.dto.query.StoreQuery;
import com.th.erp.api.masterdata.entity.Company;
import com.th.erp.api.masterdata.entity.Store;
import com.th.erp.api.masterdata.entity.StoreProduct;
import com.th.erp.api.masterdata.entity.Warehouse;
import com.th.erp.api.replenishment.entity.ReplenishmentRequest;
import com.th.erp.api.retail.entity.PosSale;
import com.th.erp.api.settlement.entity.DailySettlement;
import com.th.erp.api.masterdata.vo.StoreVO;
import com.th.erp.biz.masterdata.mapper.StoreMapper;
import com.th.erp.biz.masterdata.mapper.StoreProductMapper;
import com.th.erp.biz.masterdata.mapper.WarehouseMapper;
import com.th.erp.biz.replenishment.mapper.ReplenishmentRequestMapper;
import com.th.erp.biz.retail.mapper.PosSaleMapper;
import com.th.erp.biz.settlement.mapper.DailySettlementMapper;
import com.th.erp.biz.masterdata.service.ICompanyService;
import com.th.erp.biz.masterdata.service.IStoreService;
import com.th.erp.biz.masterdata.wrapper.StoreWrapper;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.api.common.constant.ErpStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 门店管理服务实现
 */
@Service
@RequiredArgsConstructor
public class StoreServiceImpl extends ServiceImpl<StoreMapper, Store> implements IStoreService {

    private final ICompanyService companyService;
    private final AuditLogService auditLogService;
    private final WarehouseMapper warehouseMapper;
    private final StoreProductMapper storeProductMapper;
    private final PosSaleMapper posSaleMapper;
    private final DailySettlementMapper dailySettlementMapper;
    private final ReplenishmentRequestMapper replenishmentRequestMapper;

    @Override
    @Cacheable(cacheNames = "erp:masterdata:store:page", key = "T(com.th.common.security.utils.AuthUtil).getUserId() + ':' + #body.toString()")
    public IPage<StoreVO> pageList(StoreQuery body) {
        StoreWrapper wrapper = StoreWrapper.build();
        IPage<Store> pages = page(Page.create(body), wrapper.lambda(body));
        return wrapper.pageVo(pages);
    }

    @Override
    @CacheEvict(cacheNames = "erp:masterdata:store:page", allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    public boolean save(StoreDTO body) {
        Company company = companyService.getById(body.getCompanyId());
        if (company == null) {
            throw new ServiceException("所属公司不存在");
        }
        Store store = BeanUtil.copy(body, Store.class);
        long count = count(Wrappers.<Store>lambdaQuery()
                .eq(Store::getCompanyId, store.getCompanyId())
                .eq(Store::getCode, store.getCode())
                .ne(ObjUtil.isNotEmpty(store.getId()), Store::getId, store.getId()));
        if (count > IntConst.ZERO) {
            throw new ServiceException("门店编码[" + store.getCode() + "]已存在");
        }
        boolean success = saveOrUpdate(store);
        if (success && ObjUtil.isEmpty(body.getId())) {
            Warehouse warehouse = new Warehouse();
            warehouse.setCompanyId(store.getCompanyId());
            warehouse.setStoreId(store.getId());
            warehouse.setCode("ST" + store.getId());
            warehouse.setName(store.getCode() + "门店仓");
            warehouse.setWarehouseType(ErpStatus.WarehouseType.STORE);
            warehouse.setAllowNegativeStock(0);
            warehouse.setStatus(1);
            warehouse.setAddress(store.getAddress());
            warehouseMapper.insert(warehouse);
        }
        if (success) {
            auditLogService.record(store.getCompanyId(), store.getId(), ErpStatus.AuditBizType.STORE,
                    store.getId(), ObjUtil.isEmpty(body.getId()) ? ErpStatus.AuditAction.CREATE
                            : ErpStatus.AuditAction.UPDATE, null, body);
        }
        return success;
    }

    @Override
    @CacheEvict(cacheNames = "erp:masterdata:store:page", allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    public boolean deleted(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            throw new ServiceException("请选择要删除的门店");
        }
        List<Store> stores = listByIds(ids);
        for (Long id : ids) {
            if (warehouseMapper.selectCount(Wrappers.<Warehouse>lambdaQuery()
                    .eq(Warehouse::getStoreId, id)) > IntConst.ZERO) {
                throw new ServiceException("门店下存在仓库，不能删除");
            }
            if (storeProductMapper.selectCount(Wrappers.<StoreProduct>lambdaQuery()
                    .eq(StoreProduct::getStoreId, id)) > IntConst.ZERO) {
                throw new ServiceException("门店下存在商品价格，不能删除");
            }
            if (posSaleMapper.selectCount(Wrappers.<PosSale>lambdaQuery()
                    .eq(PosSale::getStoreId, id)) > IntConst.ZERO) {
                throw new ServiceException("门店下存在销售单据，不能删除");
            }
            if (dailySettlementMapper.selectCount(Wrappers.<DailySettlement>lambdaQuery()
                    .eq(DailySettlement::getStoreId, id)) > IntConst.ZERO) {
                throw new ServiceException("门店下存在日结单据，不能删除");
            }
            if (replenishmentRequestMapper.selectCount(Wrappers.<ReplenishmentRequest>lambdaQuery()
                    .eq(ReplenishmentRequest::getStoreId, id)) > IntConst.ZERO) {
                throw new ServiceException("门店下存在补货单据，不能删除");
            }
        }
        boolean success = removeByIds(ids);
        if (success) {
            for (Store store : stores) {
                auditLogService.record(store.getCompanyId(), store.getId(), ErpStatus.AuditBizType.STORE,
                        store.getId(),
                        ErpStatus.AuditAction.DELETE, null, null);
            }
        }
        return success;
    }
}

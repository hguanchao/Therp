package com.th.erp.biz.masterdata.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.BeanUtil;
import com.th.common.jdbc.base.ServiceImpl;
import com.th.common.jdbc.provider.Page;
import com.th.common.security.utils.AuthUtil;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.masterdata.dto.PriceChangeDTO;
import com.th.erp.api.masterdata.dto.query.PriceChangeQuery;
import com.th.erp.api.masterdata.entity.PriceChange;
import com.th.erp.api.masterdata.entity.StoreProduct;
import com.th.erp.api.masterdata.vo.PriceChangeVO;
import com.th.erp.biz.masterdata.mapper.PriceChangeMapper;
import com.th.erp.biz.masterdata.service.IPriceChangeService;
import com.th.erp.biz.masterdata.service.IStoreProductService;
import com.th.erp.biz.masterdata.wrapper.PriceChangeWrapper;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.biz.platform.service.DataScopeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 门店商品调价服务实现
 */
@Service
@RequiredArgsConstructor
public class PriceChangeServiceImpl extends ServiceImpl<PriceChangeMapper, PriceChange>
        implements IPriceChangeService {

    private static final List<Integer> ACTIVE_STATUS = List.of(
            ErpStatus.PriceChange.DRAFT, ErpStatus.PriceChange.SUBMITTED);

    private final IStoreProductService storeProductService;
    private final AuditLogService auditLogService;
    private final DataScopeService dataScopeService;

    @Override
    public IPage<PriceChangeVO> pageList(PriceChangeQuery query) {
        dataScopeService.applyStoreScope(query);
        PriceChangeWrapper wrapper = PriceChangeWrapper.build();
        return wrapper.pageVo(page(Page.create(query), wrapper.lambda(query)));
    }

    @Override
    public PriceChangeVO detail(Long id) {
        PriceChange change = getById(id);
        if (change == null) {
            throw new ServiceException("调价申请不存在");
        }
        dataScopeService.requireStore(change.getStoreId());
        return BeanUtil.copy(change, PriceChangeVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PriceChangeVO save(PriceChangeDTO body) {
        StoreProduct storeProduct = storeProductService.getById(body.getStoreProductId());
        if (storeProduct == null || !Integer.valueOf(1).equals(storeProduct.getStatus())) {
            throw new ServiceException("门店商品不存在或已停用");
        }
        dataScopeService.requireStore(storeProduct.getStoreId());
        long active = count(Wrappers.<PriceChange>lambdaQuery()
                .eq(PriceChange::getStoreProductId, storeProduct.getId())
                .and(wrapper -> wrapper.in(PriceChange::getStatus, ACTIVE_STATUS)
                        .or(pending -> pending.eq(PriceChange::getStatus, ErpStatus.PriceChange.APPROVED)
                                .gt(PriceChange::getEffectiveTime, new Date())))
                .ne(body.getId() != null, PriceChange::getId, body.getId()));
        if (active > 0) {
            throw new ServiceException("该门店商品已有未完成的调价申请");
        }
        PriceChange change;
        if (body.getId() == null) {
            change = new PriceChange();
            change.setStatus(ErpStatus.PriceChange.DRAFT);
            change.setAppliedBy(AuthUtil.getUserId());
        } else {
            change = getById(body.getId());
            if (change == null) {
                throw new ServiceException("调价申请不存在");
            }
            if (change.getStatus() != ErpStatus.PriceChange.DRAFT) {
                throw new ServiceException("仅草稿调价申请可以修改");
            }
        }
        if (body.getNewPrice().compareTo(storeProduct.getRetailPrice()) == 0) {
            throw new ServiceException("新零售价与当前零售价一致");
        }
        change.setCompanyId(storeProduct.getCompanyId());
        change.setStoreId(storeProduct.getStoreId());
        change.setStoreProductId(storeProduct.getId());
        change.setProductId(storeProduct.getProductId());
        change.setOldPrice(storeProduct.getRetailPrice());
        change.setNewPrice(body.getNewPrice());
        change.setEffectiveTime(body.getEffectiveTime() == null ? new Date() : body.getEffectiveTime());
        change.setReason(body.getReason());
        saveOrUpdate(change);
        auditLogService.record(change.getCompanyId(), change.getStoreId(),
                ErpStatus.AuditBizType.PRICE_CHANGE, change.getId(),
                body.getId() == null ? ErpStatus.AuditAction.CREATE : ErpStatus.AuditAction.UPDATE,
                null, body);
        return detail(change.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PriceChangeVO submit(Long id) {
        PriceChange change = requireForUpdate(id);
        dataScopeService.requireStore(change.getStoreId());
        if (change.getStatus() == ErpStatus.PriceChange.SUBMITTED) {
            return detail(id);
        }
        if (change.getStatus() != ErpStatus.PriceChange.DRAFT) {
            throw new ServiceException("仅草稿调价申请可以提交");
        }
        validateCurrentPrice(change);
        change.setStatus(ErpStatus.PriceChange.SUBMITTED);
        updateById(change);
        auditLogService.record(change.getCompanyId(), change.getStoreId(),
                ErpStatus.AuditBizType.PRICE_CHANGE, id, ErpStatus.AuditAction.SUBMIT, null, change);
        return detail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PriceChangeVO approve(Long id) {
        PriceChange change = requireForUpdate(id);
        dataScopeService.requireStore(change.getStoreId());
        if (change.getStatus() == ErpStatus.PriceChange.APPROVED) {
            return detail(id);
        }
        if (change.getStatus() != ErpStatus.PriceChange.SUBMITTED) {
            throw new ServiceException("仅已提交调价申请可以审批");
        }
        StoreProduct storeProduct = validateCurrentPrice(change);
        if (change.getEffectiveTime() == null || !change.getEffectiveTime().after(new Date())) {
            storeProduct.setRetailPrice(change.getNewPrice());
            storeProductService.updateById(storeProduct);
        }
        change.setStatus(ErpStatus.PriceChange.APPROVED);
        change.setApprovedBy(AuthUtil.getUserId());
        change.setApprovedAt(new Date());
        updateById(change);
        auditLogService.record(change.getCompanyId(), change.getStoreId(),
                ErpStatus.AuditBizType.PRICE_CHANGE, id, ErpStatus.AuditAction.APPROVE, null, change);
        return detail(id);
    }

    @Scheduled(fixedDelay = 10_000L)
    @Transactional(rollbackFor = Exception.class)
    public void applyDuePriceChanges() {
        List<PriceChange> due = list(Wrappers.<PriceChange>lambdaQuery()
                .eq(PriceChange::getStatus, ErpStatus.PriceChange.APPROVED)
                .le(PriceChange::getEffectiveTime, new Date()));
        for (PriceChange change : due) {
            StoreProduct storeProduct = storeProductService.getById(change.getStoreProductId());
            if (storeProduct == null || storeProduct.getRetailPrice().compareTo(change.getNewPrice()) == 0) {
                continue;
            }
            if (change.getOldPrice() != null
                    && storeProduct.getRetailPrice().compareTo(change.getOldPrice()) != 0) {
                continue;
            }
            storeProduct.setRetailPrice(change.getNewPrice());
            storeProductService.updateById(storeProduct);
            auditLogService.record(change.getCompanyId(), change.getStoreId(),
                    ErpStatus.AuditBizType.PRICE_CHANGE, change.getId(),
                    ErpStatus.AuditAction.UPDATE, change.getOldPrice(), change.getNewPrice());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PriceChangeVO reject(Long id) {
        PriceChange change = requireForUpdate(id);
        dataScopeService.requireStore(change.getStoreId());
        if (change.getStatus() == ErpStatus.PriceChange.REJECTED) {
            return detail(id);
        }
        if (change.getStatus() != ErpStatus.PriceChange.SUBMITTED) {
            throw new ServiceException("仅已提交调价申请可以驳回");
        }
        change.setStatus(ErpStatus.PriceChange.REJECTED);
        change.setApprovedBy(AuthUtil.getUserId());
        change.setApprovedAt(new Date());
        updateById(change);
        auditLogService.record(change.getCompanyId(), change.getStoreId(),
                ErpStatus.AuditBizType.PRICE_CHANGE, id, ErpStatus.AuditAction.APPROVE, null, change);
        return detail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PriceChangeVO cancel(Long id) {
        PriceChange change = requireForUpdate(id);
        dataScopeService.requireStore(change.getStoreId());
        if (change.getStatus() == ErpStatus.PriceChange.CANCELLED) {
            return detail(id);
        }
        if (change.getStatus() != ErpStatus.PriceChange.DRAFT
                && change.getStatus() != ErpStatus.PriceChange.SUBMITTED) {
            throw new ServiceException("当前调价申请状态不允许取消");
        }
        change.setStatus(ErpStatus.PriceChange.CANCELLED);
        updateById(change);
        auditLogService.record(change.getCompanyId(), change.getStoreId(),
                ErpStatus.AuditBizType.PRICE_CHANGE, id, ErpStatus.AuditAction.CANCEL, null, change);
        return detail(id);
    }

    private PriceChange requireForUpdate(Long id) {
        PriceChange change = getBaseMapper().selectForUpdate(id);
        if (change == null) {
            throw new ServiceException("调价申请不存在");
        }
        return change;
    }

    private StoreProduct validateCurrentPrice(PriceChange change) {
        StoreProduct storeProduct = storeProductService.getById(change.getStoreProductId());
        if (storeProduct == null) {
            throw new ServiceException("门店商品不存在");
        }
        BigDecimal oldPrice = change.getOldPrice() == null ? BigDecimal.ZERO : change.getOldPrice();
        if (storeProduct.getRetailPrice().compareTo(oldPrice) != 0) {
            throw new ServiceException("门店商品价格已变更，请重新提交调价申请");
        }
        return storeProduct;
    }
}

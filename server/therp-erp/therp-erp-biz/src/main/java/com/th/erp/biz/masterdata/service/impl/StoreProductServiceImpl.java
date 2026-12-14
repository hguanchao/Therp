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
import com.th.erp.api.masterdata.dto.StoreProductDTO;
import com.th.erp.api.masterdata.dto.query.StoreProductQuery;
import com.th.erp.api.masterdata.entity.Store;
import com.th.erp.api.masterdata.entity.StoreProduct;
import com.th.erp.api.masterdata.vo.StoreProductVO;
import com.th.erp.biz.masterdata.mapper.StoreProductMapper;
import com.th.erp.biz.masterdata.service.IProductService;
import com.th.erp.biz.masterdata.service.IStoreProductService;
import com.th.erp.biz.masterdata.service.IStoreService;
import com.th.erp.biz.masterdata.wrapper.StoreProductWrapper;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.api.common.constant.ErpStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 门店商品管理服务实现
 */
@Service
@RequiredArgsConstructor
public class StoreProductServiceImpl extends ServiceImpl<StoreProductMapper, StoreProduct>
        implements IStoreProductService {

    private final IStoreService storeService;
    private final IProductService productService;
    private final AuditLogService auditLogService;

    @Override
    @Cacheable(cacheNames = "erp:masterdata:store-product:page", key = "T(com.th.common.security.utils.AuthUtil).getUserId() + ':' + #body.toString()")
    public IPage<StoreProductVO> pageList(StoreProductQuery body) {
        StoreProductWrapper wrapper = StoreProductWrapper.build();
        IPage<StoreProduct> pages = page(Page.create(body), wrapper.lambda(body));
        return wrapper.pageVo(pages);
    }

    @Override
    @CacheEvict(cacheNames = "erp:masterdata:store-product:page", allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    public boolean save(StoreProductDTO body) {
        Store store = storeService.getById(body.getStoreId());
        if (store == null) {
            throw new ServiceException("门店不存在");
        }
        if (!body.getCompanyId().equals(store.getCompanyId())) {
            throw new ServiceException("门店不属于所选公司");
        }
        if (productService.getById(body.getProductId()) == null) {
            throw new ServiceException("商品不存在");
        }
        if (body.getEffectiveEnd() != null && !body.getEffectiveEnd().after(body.getEffectiveStart())) {
            throw new ServiceException("生效结束时间必须晚于生效开始时间");
        }
        StoreProduct storeProduct = BeanUtil.copy(body, StoreProduct.class);
        long count = count(Wrappers.<StoreProduct>lambdaQuery()
                .eq(StoreProduct::getStoreId, storeProduct.getStoreId())
                .eq(StoreProduct::getProductId, storeProduct.getProductId())
                .ne(ObjUtil.isNotEmpty(storeProduct.getId()), StoreProduct::getId, storeProduct.getId()));
        if (count > IntConst.ZERO) {
            throw new ServiceException("该门店商品已存在");
        }
        boolean success = saveOrUpdate(storeProduct);
        if (success) {
            auditLogService.record(storeProduct.getCompanyId(), storeProduct.getStoreId(),
                    ErpStatus.AuditBizType.STORE_PRODUCT, storeProduct.getId(),
                    ObjUtil.isEmpty(body.getId()) ? ErpStatus.AuditAction.CREATE
                            : ErpStatus.AuditAction.UPDATE, null, body);
        }
        return success;
    }

    @Override
    @CacheEvict(cacheNames = "erp:masterdata:store-product:page", allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    public boolean deleted(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            throw new ServiceException("请选择要删除的门店商品");
        }
        boolean success = removeByIds(ids);
        if (success) {
            for (Long id : ids) {
                auditLogService.record(null, null, ErpStatus.AuditBizType.STORE_PRODUCT, id,
                        ErpStatus.AuditAction.DELETE, null, null);
            }
        }
        return success;
    }
}

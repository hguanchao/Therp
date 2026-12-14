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
import com.th.erp.api.masterdata.dto.ProductDTO;
import com.th.erp.api.masterdata.dto.query.ProductQuery;
import com.th.erp.api.masterdata.entity.Product;
import com.th.erp.api.masterdata.entity.StoreProduct;
import com.th.erp.api.procurement.entity.PurchaseOrderLine;
import com.th.erp.api.retail.entity.PosSaleLine;
import com.th.erp.api.masterdata.vo.ProductVO;
import com.th.erp.biz.inventory.mapper.InventoryBalanceMapper;
import com.th.erp.biz.masterdata.mapper.ProductMapper;
import com.th.erp.biz.masterdata.mapper.StoreProductMapper;
import com.th.erp.biz.procurement.mapper.PurchaseOrderLineMapper;
import com.th.erp.biz.retail.mapper.PosSaleLineMapper;
import com.th.erp.biz.masterdata.service.IProductService;
import com.th.erp.biz.masterdata.wrapper.ProductWrapper;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.api.common.constant.ErpStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 商品管理服务实现
 */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements IProductService {

    private final AuditLogService auditLogService;
    private final StoreProductMapper storeProductMapper;
    private final PosSaleLineMapper posSaleLineMapper;
    private final PurchaseOrderLineMapper purchaseOrderLineMapper;
    private final InventoryBalanceMapper inventoryBalanceMapper;

    @Override
    @Cacheable(cacheNames = "erp:masterdata:product:page", key = "T(com.th.common.security.utils.AuthUtil).getUserId() + ':' + #body.toString()")
    public IPage<ProductVO> pageList(ProductQuery body) {
        ProductWrapper wrapper = ProductWrapper.build();
        IPage<Product> pages = page(Page.create(body), wrapper.lambda(body));
        return wrapper.pageVo(pages);
    }

    @Override
    @CacheEvict(cacheNames = "erp:masterdata:product:page", allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    public boolean save(ProductDTO body) {
        Product product = BeanUtil.copy(body, Product.class);
        long count = count(Wrappers.<Product>lambdaQuery()
                .eq(Product::getCode, product.getCode())
                .ne(ObjUtil.isNotEmpty(product.getId()), Product::getId, product.getId()));
        if (count > IntConst.ZERO) {
            throw new ServiceException("商品编码[" + product.getCode() + "]已存在");
        }
        boolean success = saveOrUpdate(product);
        if (success) {
            auditLogService.record(null, null, ErpStatus.AuditBizType.PRODUCT, product.getId(),
                    ObjUtil.isEmpty(body.getId()) ? ErpStatus.AuditAction.CREATE
                            : ErpStatus.AuditAction.UPDATE, null, body);
        }
        return success;
    }

    @Override
    @CacheEvict(cacheNames = "erp:masterdata:product:page", allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    public boolean deleted(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            throw new ServiceException("请选择要删除的商品");
        }
        for (Long id : ids) {
            if (storeProductMapper.selectCount(Wrappers.<StoreProduct>lambdaQuery()
                    .eq(StoreProduct::getProductId, id)) > IntConst.ZERO) {
                throw new ServiceException("商品已配置门店价格，不能删除");
            }
            if (posSaleLineMapper.selectCount(Wrappers.<PosSaleLine>lambdaQuery()
                    .eq(PosSaleLine::getProductId, id)) > IntConst.ZERO) {
                throw new ServiceException("商品已被销售单据使用，不能删除");
            }
            if (purchaseOrderLineMapper.selectCount(Wrappers.<PurchaseOrderLine>lambdaQuery()
                    .eq(PurchaseOrderLine::getProductId, id)) > IntConst.ZERO) {
                throw new ServiceException("商品已被采购单据使用，不能删除");
            }
            if (inventoryBalanceMapper.countByProductId(id) > IntConst.ZERO) {
                throw new ServiceException("商品存在库存记录，不能删除");
            }
        }
        boolean success = removeByIds(ids);
        if (success) {
            for (Long id : ids) {
                auditLogService.record(null, null, ErpStatus.AuditBizType.PRODUCT, id,
                        ErpStatus.AuditAction.DELETE, null, null);
            }
        }
        return success;
    }
}

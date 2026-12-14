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
import com.th.erp.api.masterdata.dto.ProductBarcodeDTO;
import com.th.erp.api.masterdata.dto.query.ProductBarcodeQuery;
import com.th.erp.api.masterdata.entity.ProductBarcode;
import com.th.erp.api.masterdata.vo.ProductBarcodeVO;
import com.th.erp.biz.masterdata.mapper.ProductBarcodeMapper;
import com.th.erp.biz.masterdata.service.IProductBarcodeService;
import com.th.erp.biz.masterdata.service.IProductService;
import com.th.erp.biz.masterdata.wrapper.ProductBarcodeWrapper;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.api.common.constant.ErpStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 商品条码管理服务实现
 */
@Service
@RequiredArgsConstructor
public class ProductBarcodeServiceImpl extends ServiceImpl<ProductBarcodeMapper, ProductBarcode>
        implements IProductBarcodeService {

    private final IProductService productService;
    private final AuditLogService auditLogService;

    @Override
    public IPage<ProductBarcodeVO> pageList(ProductBarcodeQuery body) {
        ProductBarcodeWrapper wrapper = ProductBarcodeWrapper.build();
        IPage<ProductBarcode> pages = page(Page.create(body), wrapper.lambda(body));
        return wrapper.pageVo(pages);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(ProductBarcodeDTO body) {
        if (productService.getById(body.getProductId()) == null) {
            throw new ServiceException("商品不存在");
        }
        ProductBarcode productBarcode = BeanUtil.copy(body, ProductBarcode.class);
        long count = count(Wrappers.<ProductBarcode>lambdaQuery()
                .eq(ProductBarcode::getBarcode, productBarcode.getBarcode())
                .ne(ObjUtil.isNotEmpty(productBarcode.getId()), ProductBarcode::getId, productBarcode.getId()));
        if (count > IntConst.ZERO) {
            throw new ServiceException("条码[" + productBarcode.getBarcode() + "]已存在");
        }
        boolean success = saveOrUpdate(productBarcode);
        if (success) {
            auditLogService.record(null, null, ErpStatus.AuditBizType.PRODUCT, productBarcode.getProductId(),
                    ObjUtil.isEmpty(body.getId()) ? ErpStatus.AuditAction.CREATE
                            : ErpStatus.AuditAction.UPDATE, null, body);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleted(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            throw new ServiceException("请选择要删除的商品条码");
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

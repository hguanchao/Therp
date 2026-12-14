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
import com.th.erp.api.masterdata.dto.SupplierDTO;
import com.th.erp.api.masterdata.dto.query.SupplierQuery;
import com.th.erp.api.masterdata.entity.Supplier;
import com.th.erp.api.procurement.entity.PurchaseOrder;
import com.th.erp.api.procurement.entity.PurchaseReceipt;
import com.th.erp.api.masterdata.vo.SupplierVO;
import com.th.erp.biz.masterdata.mapper.SupplierMapper;
import com.th.erp.biz.procurement.mapper.PurchaseOrderMapper;
import com.th.erp.biz.procurement.mapper.PurchaseReceiptMapper;
import com.th.erp.biz.masterdata.service.ISupplierService;
import com.th.erp.biz.masterdata.wrapper.SupplierWrapper;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.api.common.constant.ErpStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 供应商管理服务实现
 */
@Service
@RequiredArgsConstructor
public class SupplierServiceImpl extends ServiceImpl<SupplierMapper, Supplier> implements ISupplierService {

    private final AuditLogService auditLogService;
    private final PurchaseOrderMapper purchaseOrderMapper;
    private final PurchaseReceiptMapper purchaseReceiptMapper;

    @Override
    public IPage<SupplierVO> pageList(SupplierQuery body) {
        SupplierWrapper wrapper = SupplierWrapper.build();
        IPage<Supplier> pages = page(Page.create(body), wrapper.lambda(body));
        return wrapper.pageVo(pages);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(SupplierDTO body) {
        Supplier supplier = BeanUtil.copy(body, Supplier.class);
        long count = count(Wrappers.<Supplier>lambdaQuery()
                .eq(Supplier::getCode, supplier.getCode())
                .ne(ObjUtil.isNotEmpty(supplier.getId()), Supplier::getId, supplier.getId()));
        if (count > IntConst.ZERO) {
            throw new ServiceException("供应商编码[" + supplier.getCode() + "]已存在");
        }
        boolean success = saveOrUpdate(supplier);
        if (success) {
            auditLogService.record(null, null, ErpStatus.AuditBizType.SUPPLIER, supplier.getId(),
                    ObjUtil.isEmpty(body.getId()) ? ErpStatus.AuditAction.CREATE
                            : ErpStatus.AuditAction.UPDATE, null, body);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleted(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            throw new ServiceException("请选择要删除的供应商");
        }
        for (Long id : ids) {
            if (purchaseOrderMapper.selectCount(Wrappers.<PurchaseOrder>lambdaQuery()
                    .eq(PurchaseOrder::getSupplierId, id)) > IntConst.ZERO) {
                throw new ServiceException("供应商已被采购订单使用，不能删除");
            }
            if (purchaseReceiptMapper.selectCount(Wrappers.<PurchaseReceipt>lambdaQuery()
                    .eq(PurchaseReceipt::getSupplierId, id)) > IntConst.ZERO) {
                throw new ServiceException("供应商已被采购收货使用，不能删除");
            }
        }
        boolean success = removeByIds(ids);
        if (success) {
            for (Long id : ids) {
                auditLogService.record(null, null, ErpStatus.AuditBizType.SUPPLIER, id,
                        ErpStatus.AuditAction.DELETE, null, null);
            }
        }
        return success;
    }
}

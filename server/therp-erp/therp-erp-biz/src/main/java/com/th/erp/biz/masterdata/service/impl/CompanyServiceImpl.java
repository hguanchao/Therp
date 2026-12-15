package com.th.erp.biz.masterdata.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.constant.IntConst;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.security.model.AuthUser;
import com.th.common.security.utils.AuthUtil;
import com.th.common.jdbc.base.ServiceImpl;
import com.th.common.jdbc.provider.Page;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.masterdata.dto.CompanyDTO;
import com.th.erp.api.masterdata.dto.query.CompanyQuery;
import com.th.erp.api.masterdata.entity.Company;
import com.th.erp.api.masterdata.entity.Store;
import com.th.erp.api.masterdata.entity.Warehouse;
import com.th.erp.api.masterdata.vo.CompanyVO;
import com.th.erp.biz.finance.service.IFinAccountService;
import com.th.erp.biz.masterdata.mapper.CompanyMapper;
import com.th.erp.biz.masterdata.mapper.StoreMapper;
import com.th.erp.biz.masterdata.mapper.WarehouseMapper;
import com.th.erp.biz.masterdata.service.ICompanyService;
import com.th.erp.biz.masterdata.wrapper.CompanyWrapper;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.biz.platform.service.DataScopeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * 公司管理服务实现
 */
@Service
@RequiredArgsConstructor
public class CompanyServiceImpl extends ServiceImpl<CompanyMapper, Company> implements ICompanyService {

    private final IFinAccountService finAccountService;
    private final AuditLogService auditLogService;
    private final DataScopeService dataScopeService;
    private final StoreMapper storeMapper;
    private final WarehouseMapper warehouseMapper;

    @Override
    public IPage<CompanyVO> pageList(CompanyQuery body) {
        AuthUser user = AuthUtil.getUser();
        if (!dataScopeService.isUnrestricted(user)) {
            Set<Long> companyIds = dataScopeService.accessibleCompanyIds(user);
            if (companyIds.isEmpty()) {
                return Page.of(body.getCurrent(), body.getSize());
            }
            body.setAllowedCompanyIds(companyIds);
        }
        CompanyWrapper wrapper = CompanyWrapper.build();
        IPage<Company> pages = page(Page.create(body), wrapper.lambda(body));
        return wrapper.pageVo(pages);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(CompanyDTO body) {
        if (ObjUtil.isNotEmpty(body.getId())) {
            dataScopeService.requireCompany(body.getId());
        }
        Company company = BeanUtil.copy(body, Company.class);
        long count = count(Wrappers.<Company>lambdaQuery()
                .eq(Company::getCode, company.getCode())
                .ne(ObjUtil.isNotEmpty(company.getId()), Company::getId, company.getId()));
        if (count > IntConst.ZERO) {
            throw new ServiceException("公司编码[" + company.getCode() + "]已存在");
        }
        boolean success = saveOrUpdate(company);
        if (success && ObjUtil.isEmpty(body.getId())) {
            finAccountService.initDefaults(company.getId());
        }
        if (success) {
            auditLogService.record(company.getId(), null, ErpStatus.AuditBizType.COMPANY,
                    company.getId(), ObjUtil.isEmpty(body.getId())
                            ? ErpStatus.AuditAction.CREATE
                            : ErpStatus.AuditAction.UPDATE,
                    null, body);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleted(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            throw new ServiceException("请选择要删除的公司");
        }
        for (Long id : ids) {
            dataScopeService.requireCompany(id);
            if (storeMapper.selectCount(Wrappers.<Store>lambdaQuery()
                    .eq(Store::getCompanyId, id)) > IntConst.ZERO) {
                throw new ServiceException("公司下存在门店，不能删除");
            }
            if (warehouseMapper.selectCount(Wrappers.<Warehouse>lambdaQuery()
                    .eq(Warehouse::getCompanyId, id)) > IntConst.ZERO) {
                throw new ServiceException("公司下存在仓库，不能删除");
            }
        }
        boolean success = removeByIds(ids);
        if (success) {
            for (Long id : ids) {
                auditLogService.record(id, null,
                        ErpStatus.AuditBizType.COMPANY, id,
                        ErpStatus.AuditAction.DELETE, null, null);
            }
        }
        return success;
    }
}

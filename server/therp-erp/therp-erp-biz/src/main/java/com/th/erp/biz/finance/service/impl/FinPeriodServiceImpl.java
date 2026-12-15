package com.th.erp.biz.finance.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.ServiceImpl;
import com.th.common.jdbc.provider.Page;
import com.th.common.security.utils.AuthUtil;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.finance.dto.query.FinPeriodQuery;
import com.th.erp.api.finance.entity.FinPeriod;
import com.th.erp.api.finance.entity.FinVoucher;
import com.th.erp.api.finance.vo.FinPeriodVO;
import com.th.erp.biz.finance.mapper.FinPeriodMapper;
import com.th.erp.biz.finance.mapper.FinVoucherMapper;
import com.th.erp.biz.finance.service.IFinPeriodService;
import com.th.erp.biz.finance.wrapper.FinPeriodWrapper;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.platform.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * 会计期间服务实现
 */
@Service
@RequiredArgsConstructor
public class FinPeriodServiceImpl extends ServiceImpl<FinPeriodMapper, FinPeriod> implements IFinPeriodService {

    private final FinVoucherMapper voucherMapper;
    private final DataScopeService dataScopeService;
    private final AuditLogService auditLogService;

    @Override
    public IPage<FinPeriodVO> pageList(FinPeriodQuery query) {
        dataScopeService.applyCompanyScope(query);
        FinPeriodWrapper wrapper = FinPeriodWrapper.build();
        return wrapper.pageVo(page(Page.create(query), wrapper.lambda(query)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FinPeriodVO open(Long companyId, String period) {
        dataScopeService.requireCompany(companyId);
        validatePeriod(period);
        FinPeriod entity = find(companyId, period);
        if (entity == null) {
            entity = new FinPeriod();
            entity.setId(IdWorker.getId());
            entity.setCompanyId(companyId);
            entity.setPeriod(period);
            entity.setStatus(ErpStatus.FinancePeriod.OPEN);
            entity.setCreateUser(AuthUtil.getUserId());
            entity.setUpdateUser(AuthUtil.getUserId());
            getBaseMapper().insertIfAbsent(entity);
            entity = find(companyId, period);
            if (entity == null) {
                throw new ServiceException("会计期间创建失败");
            }
        } else if (entity.getStatus() == ErpStatus.FinancePeriod.CLOSED) {
            throw new ServiceException("会计期间已关闭，不能重复打开");
        }
        auditLogService.record(companyId, null, ErpStatus.AuditBizType.FINANCE_PERIOD, entity.getId(),
                ErpStatus.AuditAction.OPEN, null, entity);
        return BeanUtil.copy(entity, FinPeriodVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FinPeriodVO close(Long companyId, String period) {
        dataScopeService.requireCompany(companyId);
        validatePeriod(period);
        FinPeriod entity = find(companyId, period);
        if (entity == null) {
            throw new ServiceException("会计期间不存在");
        }
        if (entity.getStatus() == ErpStatus.FinancePeriod.CLOSED) {
            return BeanUtil.copy(entity, FinPeriodVO.class);
        }
        long draftCount = voucherMapper.selectCount(Wrappers.<FinVoucher>lambdaQuery()
                .eq(FinVoucher::getCompanyId, companyId)
                .eq(FinVoucher::getPeriod, period)
                .eq(FinVoucher::getStatus, ErpStatus.Voucher.DRAFT));
        if (draftCount > 0) {
            throw new ServiceException("存在未过账凭证，不能关账");
        }
        entity.setStatus(ErpStatus.FinancePeriod.CLOSED);
        entity.setClosedBy(AuthUtil.getUserId());
        entity.setClosedAt(new Date());
        updateById(entity);
        auditLogService.record(companyId, null, ErpStatus.AuditBizType.FINANCE_PERIOD, entity.getId(),
                ErpStatus.AuditAction.CLOSE, null, entity);
        return BeanUtil.copy(entity, FinPeriodVO.class);
    }

    private FinPeriod find(Long companyId, String period) {
        return getOne(Wrappers.<FinPeriod>lambdaQuery()
                .eq(FinPeriod::getCompanyId, companyId)
                .eq(FinPeriod::getPeriod, period)
                .last("LIMIT 1"));
    }

    private void validatePeriod(String period) {
        if (StrUtil.isBlank(period) || !period.matches("\\d{4}-\\d{2}")) {
            throw new ServiceException("会计期间格式必须为 yyyy-MM");
        }
    }
}

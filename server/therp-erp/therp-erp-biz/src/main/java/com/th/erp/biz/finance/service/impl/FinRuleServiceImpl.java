package com.th.erp.biz.finance.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.jdbc.base.ServiceImpl;
import com.th.common.jdbc.provider.Page;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.finance.dto.FinRuleDTO;
import com.th.erp.api.finance.dto.query.FinRuleQuery;
import com.th.erp.api.finance.entity.FinAccount;
import com.th.erp.api.finance.entity.FinRule;
import com.th.erp.api.finance.vo.FinRuleVO;
import com.th.erp.biz.finance.mapper.FinAccountMapper;
import com.th.erp.biz.finance.mapper.FinRuleMapper;
import com.th.erp.biz.finance.service.IFinRuleService;
import com.th.erp.biz.finance.wrapper.FinRuleWrapper;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.platform.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 记账规则服务实现
 */
@Service
@RequiredArgsConstructor
public class FinRuleServiceImpl extends ServiceImpl<FinRuleMapper, FinRule> implements IFinRuleService {

    private final FinAccountMapper accountMapper;
    private final DataScopeService dataScopeService;
    private final AuditLogService auditLogService;

    @Override
    public IPage<FinRuleVO> pageList(FinRuleQuery query) {
        dataScopeService.applyCompanyScope(query);
        FinRuleWrapper wrapper = FinRuleWrapper.build();
        return wrapper.pageVo(page(Page.create(query), wrapper.lambda(query)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FinRuleVO save(FinRuleDTO body) {
        dataScopeService.requireCompany(body.getCompanyId());
        if (body.getDebitAccountId().equals(body.getCreditAccountId())) {
            throw new ServiceException("借方科目和贷方科目不能相同");
        }
        FinAccount debit = accountMapper.selectById(body.getDebitAccountId());
        FinAccount credit = accountMapper.selectById(body.getCreditAccountId());
        if (debit == null || credit == null
                || !body.getCompanyId().equals(debit.getCompanyId())
                || !body.getCompanyId().equals(credit.getCompanyId())) {
            throw new ServiceException("记账规则科目不存在或不属于所选公司");
        }
        if (!Integer.valueOf(1).equals(debit.getStatus()) || !Integer.valueOf(1).equals(credit.getStatus())) {
            throw new ServiceException("记账规则科目必须为启用状态");
        }
        long count = count(Wrappers.<FinRule>lambdaQuery()
                .eq(FinRule::getCompanyId, body.getCompanyId())
                .eq(FinRule::getBizType, body.getBizType())
                .ne(ObjUtil.isNotEmpty(body.getId()), FinRule::getId, body.getId()));
        if (count > 0) {
            throw new ServiceException("该业务类型的记账规则已存在");
        }
        FinRule rule = BeanUtil.copy(body, FinRule.class);
        if (rule.getStatus() == null) {
            rule.setStatus(1);
        }
        boolean isCreate = ObjUtil.isEmpty(body.getId());
        saveOrUpdate(rule);
        auditLogService.record(rule.getCompanyId(), null, ErpStatus.AuditBizType.FINANCE_RULE,
                rule.getId(), isCreate ? ErpStatus.AuditAction.CREATE : ErpStatus.AuditAction.UPDATE,
                null, body);
        return BeanUtil.copy(getById(rule.getId()), FinRuleVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleted(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            throw new ServiceException("请选择要删除的记账规则");
        }
        listByIds(ids).forEach(rule -> dataScopeService.requireCompany(rule.getCompanyId()));
        List<FinRule> rules = listByIds(ids);
        boolean success = removeByIds(ids);
        if (success) {
            rules.forEach(rule -> auditLogService.record(rule.getCompanyId(), null,
                    ErpStatus.AuditBizType.FINANCE_RULE, rule.getId(),
                    ErpStatus.AuditAction.DELETE, null, null));
        }
        return success;
    }
}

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
import com.th.erp.api.finance.dto.FinAccountDTO;
import com.th.erp.api.finance.dto.query.FinAccountQuery;
import com.th.erp.api.finance.entity.FinAccount;
import com.th.erp.api.finance.entity.FinVoucherLine;
import com.th.erp.api.finance.entity.FinRule;
import com.th.erp.api.finance.vo.FinAccountVO;
import com.th.erp.biz.finance.mapper.FinAccountMapper;
import com.th.erp.biz.finance.mapper.FinRuleMapper;
import com.th.erp.biz.finance.mapper.FinVoucherLineMapper;
import com.th.erp.biz.finance.service.IFinAccountService;
import com.th.erp.biz.finance.wrapper.FinAccountWrapper;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.platform.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 会计科目服务实现
 */
@Service
@RequiredArgsConstructor
public class FinAccountServiceImpl extends ServiceImpl<FinAccountMapper, FinAccount>
        implements IFinAccountService {

    private final FinRuleMapper ruleMapper;
    private final FinVoucherLineMapper voucherLineMapper;
    private final DataScopeService dataScopeService;
    private final AuditLogService auditLogService;

    @Override
    public IPage<FinAccountVO> pageList(FinAccountQuery query) {
        dataScopeService.applyCompanyScope(query);
        FinAccountWrapper wrapper = FinAccountWrapper.build();
        return wrapper.pageVo(page(Page.create(query), wrapper.lambda(query)));
    }

    @Override
    public List<FinAccountVO> listByCompany(Long companyId) {
        dataScopeService.requireCompanyContext(companyId);
        return FinAccountWrapper.build().listVo(list(Wrappers.<FinAccount>lambdaQuery()
                .eq(FinAccount::getCompanyId, companyId)
                .orderByAsc(FinAccount::getCode)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FinAccountVO save(FinAccountDTO body) {
        dataScopeService.requireCompany(body.getCompanyId());
        long count = count(Wrappers.<FinAccount>lambdaQuery()
                .eq(FinAccount::getCompanyId, body.getCompanyId())
                .eq(FinAccount::getCode, body.getCode())
                .ne(ObjUtil.isNotEmpty(body.getId()), FinAccount::getId, body.getId()));
        if (count > 0) {
            throw new ServiceException("科目编码[" + body.getCode() + "]已存在");
        }
        FinAccount account = BeanUtil.copy(body, FinAccount.class);
        if (account.getIsLeaf() == null) {
            account.setIsLeaf(1);
        }
        if (account.getStatus() == null) {
            account.setStatus(1);
        }
        boolean isCreate = ObjUtil.isEmpty(body.getId());
        saveOrUpdate(account);
        auditLogService.record(account.getCompanyId(), null, ErpStatus.AuditBizType.FINANCE_ACCOUNT,
                account.getId(), isCreate ? ErpStatus.AuditAction.CREATE : ErpStatus.AuditAction.UPDATE,
                null, body);
        return BeanUtil.copy(getById(account.getId()), FinAccountVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleted(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            throw new ServiceException("请选择要删除的会计科目");
        }
        listByIds(ids).forEach(account -> dataScopeService.requireCompany(account.getCompanyId()));
        long ruleCount = ruleMapper.selectCount(Wrappers.<FinRule>lambdaQuery()
                .and(w -> w.in(FinRule::getDebitAccountId, ids).or().in(FinRule::getCreditAccountId, ids)));
        if (ruleCount > 0) {
            throw new ServiceException("会计科目已被记账规则使用，不能删除");
        }
        long lineCount = voucherLineMapper.countByAccountIds(ids);
        if (lineCount > 0) {
            throw new ServiceException("会计科目已被凭证使用，不能删除");
        }
        List<FinAccount> accounts = listByIds(ids);
        boolean success = removeByIds(ids);
        if (success) {
            accounts.forEach(account -> auditLogService.record(account.getCompanyId(), null,
                    ErpStatus.AuditBizType.FINANCE_ACCOUNT, account.getId(),
                    ErpStatus.AuditAction.DELETE, null, null));
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initDefaults(Long companyId) {
        FinAccount inventory = ensureAccount(companyId, ErpStatus.AccountCode.INVENTORY, "库存商品",
                ErpStatus.AccountCategory.ASSET, ErpStatus.AccountDirection.DEBIT);
        FinAccount payable = ensureAccount(companyId, ErpStatus.AccountCode.PAYABLE, "应付账款—暂估",
                ErpStatus.AccountCategory.LIABILITY, ErpStatus.AccountDirection.CREDIT);
        ensureAccount(companyId, ErpStatus.AccountCode.INPUT_TAX, "应交税费—待认证进项税额",
                ErpStatus.AccountCategory.LIABILITY, ErpStatus.AccountDirection.DEBIT);
        ensureAccount(companyId, ErpStatus.AccountCode.OUTPUT_TAX, "应交税费—应交增值税（销项税额）",
                ErpStatus.AccountCategory.LIABILITY, ErpStatus.AccountDirection.CREDIT);
        FinAccount cash = ensureAccount(companyId, ErpStatus.AccountCode.CASH, "库存现金",
                ErpStatus.AccountCategory.ASSET, ErpStatus.AccountDirection.DEBIT);
        FinAccount bank = ensureAccount(companyId, ErpStatus.AccountCode.BANK, "银行存款",
                ErpStatus.AccountCategory.ASSET, ErpStatus.AccountDirection.DEBIT);
        FinAccount otherMoney = ensureAccount(companyId, ErpStatus.AccountCode.OTHER_MONEY, "其他货币资金",
                ErpStatus.AccountCategory.ASSET, ErpStatus.AccountDirection.DEBIT);
        FinAccount cashDiff = ensureAccount(companyId, ErpStatus.AccountCode.CASH_DIFF, "待处理财产损溢",
                ErpStatus.AccountCategory.ASSET, ErpStatus.AccountDirection.DEBIT);
        FinAccount revenue = ensureAccount(companyId, ErpStatus.AccountCode.REVENUE, "主营业务收入",
                ErpStatus.AccountCategory.PROFIT_LOSS, ErpStatus.AccountDirection.CREDIT);
        FinAccount cost = ensureAccount(companyId, ErpStatus.AccountCode.COST, "主营业务成本",
                ErpStatus.AccountCategory.COST, ErpStatus.AccountDirection.DEBIT);

        ensureRule(companyId, ErpStatus.FinRuleBizType.PURCHASE, inventory.getId(), payable.getId(), "采购入库暂估");
        ensureRule(companyId, ErpStatus.FinRuleBizType.SALES, cash.getId(), revenue.getId(), "销售收款");
        ensureRule(companyId, ErpStatus.FinRuleBizType.SALES_COST, cost.getId(), inventory.getId(), "销售成本结转");
        ensureRule(companyId, ErpStatus.FinRuleBizType.CASH_DIFF, cashDiff.getId(), cash.getId(), "现金长短款");
        ensureRule(companyId, ErpStatus.FinRuleBizType.PAYMENT_DIFF, bank.getId(), otherMoney.getId(), "支付渠道差异");
    }

    private FinAccount ensureAccount(Long companyId, String code, String name, int category, int direction) {
        FinAccount account = getOne(Wrappers.<FinAccount>lambdaQuery()
                .eq(FinAccount::getCompanyId, companyId)
                .eq(FinAccount::getCode, code)
                .last("LIMIT 1"));
        if (account != null) {
            return account;
        }
        account = new FinAccount();
        account.setCompanyId(companyId);
        account.setCode(code);
        account.setName(name);
        account.setCategory(category);
        account.setDirection(direction);
        account.setIsLeaf(1);
        account.setStatus(1);
        save(account);
        return account;
    }

    private void ensureRule(Long companyId, int bizType, Long debitAccountId, Long creditAccountId, String remark) {
        long count = ruleMapper.selectCount(Wrappers.<FinRule>lambdaQuery()
                .eq(FinRule::getCompanyId, companyId)
                .eq(FinRule::getBizType, bizType));
        if (count > 0) {
            return;
        }
        FinRule rule = new FinRule();
        rule.setCompanyId(companyId);
        rule.setBizType(bizType);
        rule.setDebitAccountId(debitAccountId);
        rule.setCreditAccountId(creditAccountId);
        rule.setStatus(1);
        rule.setRemark(remark);
        ruleMapper.insert(rule);
    }
}

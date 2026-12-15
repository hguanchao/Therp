package com.th.erp.biz.finance.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.DateUtil;
import com.th.common.security.utils.AuthUtil;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.finance.entity.FinAccount;
import com.th.erp.api.finance.entity.FinPeriod;
import com.th.erp.api.finance.entity.FinRule;
import com.th.erp.api.finance.entity.FinVoucher;
import com.th.erp.api.finance.entity.FinVoucherLine;
import com.th.erp.biz.common.util.AmountUtil;
import com.th.erp.biz.finance.mapper.FinAccountMapper;
import com.th.erp.biz.finance.mapper.FinPeriodMapper;
import com.th.erp.biz.finance.mapper.FinRuleMapper;
import com.th.erp.biz.finance.mapper.FinVoucherLineMapper;
import com.th.erp.biz.finance.mapper.FinVoucherMapper;
import com.th.erp.biz.finance.model.VoucherLineSpec;
import com.th.erp.biz.platform.service.SequenceService;
import com.th.erp.biz.platform.service.ErpConfigService;
import com.th.erp.biz.platform.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 会计凭证生成与过账
 */
@Service
@RequiredArgsConstructor
public class VoucherService {

    private final FinVoucherMapper voucherMapper;
    private final FinVoucherLineMapper voucherLineMapper;
    private final FinAccountMapper accountMapper;
    private final FinPeriodMapper periodMapper;
    private final FinRuleMapper ruleMapper;
    private final SequenceService sequenceService;
    private final ErpConfigService configService;
    private final AuditLogService auditLogService;

    @Transactional(rollbackFor = Exception.class)
    public FinVoucher generate(Long companyId, Date voucherDate, Integer sourceType, Long sourceId,
                               List<VoucherLineSpec> specs) {
        FinVoucher existing = voucherMapper.selectOne(Wrappers.<FinVoucher>lambdaQuery()
                .eq(FinVoucher::getSourceType, sourceType)
                .eq(FinVoucher::getSourceId, sourceId)
                .ne(FinVoucher::getStatus, ErpStatus.Voucher.REVERSED)
                .last("LIMIT 1"));
        if (existing != null) {
            return existing;
        }
        List<VoucherLineSpec> lines = specs.stream()
                .filter(spec -> AmountUtil.nvl(spec.debit()).signum() != 0
                        || AmountUtil.nvl(spec.credit()).signum() != 0)
                .toList();
        if (lines.isEmpty()) {
            throw new ServiceException("凭证分录不能为空");
        }
        BigDecimal totalDebit = lines.stream().map(spec -> AmountUtil.nvl(spec.debit()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCredit = lines.stream().map(spec -> AmountUtil.nvl(spec.credit()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new ServiceException("凭证借贷不平衡");
        }
        Date date = voucherDate == null ? new Date() : voucherDate;
        String period = DateUtil.format(date, "yyyy-MM");
        FinPeriod finPeriod = ensurePeriod(companyId, period);
        if (finPeriod.getStatus() != null && finPeriod.getStatus() == ErpStatus.FinancePeriod.CLOSED) {
            throw new ServiceException("会计期间已关闭");
        }
        String voucherNo = sequenceService.nextNo(companyId, ErpStatus.SequenceType.VOUCHER,
                "记-", DateUtil.format(date, "yyyyMM"), "-", 4);
        FinVoucher voucher = new FinVoucher();
        voucher.setCompanyId(companyId);
        voucher.setVoucherNo(voucherNo);
        voucher.setVoucherDate(date);
        voucher.setPeriod(period);
        voucher.setSourceType(sourceType);
        voucher.setSourceId(sourceId);
        boolean autoPost = configService.bool("ERP_VOUCHER_AUTO_POST", true);
        voucher.setStatus(autoPost ? ErpStatus.Voucher.POSTED : ErpStatus.Voucher.DRAFT);
        voucher.setTotalDebit(totalDebit);
        voucher.setTotalCredit(totalCredit);
        if (autoPost) {
            voucher.setPostedAt(new Date());
            voucher.setPostedBy(AuthUtil.getUserId());
        }
        voucher.setVersion(0);
        voucherMapper.insert(voucher);
        int lineNo = 1;
        for (VoucherLineSpec spec : lines) {
            FinVoucherLine line = new FinVoucherLine();
            line.setVoucherId(voucher.getId());
            line.setLineNo(lineNo++);
            line.setAccountId(spec.accountId());
            line.setSummary(spec.summary());
            line.setDebit(AmountUtil.nvl(spec.debit()));
            line.setCredit(AmountUtil.nvl(spec.credit()));
            line.setStoreId(spec.storeId());
            line.setProductId(spec.productId());
            voucherLineMapper.insert(line);
        }
        auditLogService.record(companyId, null, ErpStatus.AuditBizType.VOUCHER, voucher.getId(),
                autoPost ? ErpStatus.AuditAction.POST : ErpStatus.AuditAction.CREATE, null, voucher);
        return voucher;
    }

    @Transactional(rollbackFor = Exception.class)
    public FinVoucher post(Long id) {
        FinVoucher voucher = voucherMapper.selectById(id);
        if (voucher == null) {
            throw new ServiceException("凭证不存在");
        }
        if (voucher.getStatus() == ErpStatus.Voucher.POSTED) {
            return voucher;
        }
        if (voucher.getStatus() != ErpStatus.Voucher.DRAFT) {
            throw new ServiceException("当前凭证状态不允许过账");
        }
        FinPeriod period = ensurePeriod(voucher.getCompanyId(), voucher.getPeriod());
        if (period.getStatus() == ErpStatus.FinancePeriod.CLOSED) {
            throw new ServiceException("会计期间已关闭");
        }
        voucher.setStatus(ErpStatus.Voucher.POSTED);
        voucher.setPostedAt(new Date());
        voucher.setPostedBy(AuthUtil.getUserId());
        voucher.setVersion(AmountUtil.nvl(BigDecimal.valueOf(voucher.getVersion() == null ? 0 : voucher.getVersion()))
                .intValue() + 1);
        voucherMapper.updateById(voucher);
        auditLogService.record(voucher.getCompanyId(), null, ErpStatus.AuditBizType.VOUCHER, id,
                ErpStatus.AuditAction.POST, null, voucher);
        return voucher;
    }

    @Transactional(rollbackFor = Exception.class)
    public FinVoucher reverse(Long id, String reason) {
        FinVoucher original = voucherMapper.selectById(id);
        if (original == null) {
            throw new ServiceException("凭证不存在");
        }
        if (original.getStatus() != ErpStatus.Voucher.POSTED) {
            throw new ServiceException("仅已过账凭证可以红冲");
        }
        List<FinVoucherLine> originalLines = voucherLineMapper.listByVoucherId(id);
        List<VoucherLineSpec> reverseLines = new ArrayList<>();
        for (FinVoucherLine line : originalLines) {
            reverseLines.add(new VoucherLineSpec(line.getAccountId(),
                    "红冲：" + line.getSummary(), line.getCredit(), line.getDebit(),
                    line.getStoreId(), line.getProductId()));
        }
        FinVoucher reverse = generate(original.getCompanyId(), new Date(),
                ErpStatus.VoucherSource.REVERSAL, original.getId(), reverseLines);
        if (reverse.getStatus() == ErpStatus.Voucher.DRAFT) {
            reverse.setStatus(ErpStatus.Voucher.POSTED);
            reverse.setPostedAt(new Date());
            reverse.setPostedBy(AuthUtil.getUserId());
            voucherMapper.updateById(reverse);
        }
        reverse.setReversedVoucherId(original.getId());
        voucherMapper.updateById(reverse);
        original.setStatus(ErpStatus.Voucher.REVERSED);
        original.setVersion((original.getVersion() == null ? 0 : original.getVersion()) + 1);
        voucherMapper.updateById(original);
        auditLogService.record(original.getCompanyId(), null, ErpStatus.AuditBizType.VOUCHER, id,
                ErpStatus.AuditAction.REVERSE, null,
                "红冲原因：" + reason + "，红字凭证id：" + reverse.getId());
        return reverse;
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelDraft(Long id) {
        FinVoucher voucher = voucherMapper.selectById(id);
        if (voucher != null && voucher.getStatus() == ErpStatus.Voucher.DRAFT) {
            voucher.setStatus(ErpStatus.Voucher.REVERSED);
            voucher.setVersion((voucher.getVersion() == null ? 0 : voucher.getVersion()) + 1);
            voucherMapper.updateById(voucher);
            auditLogService.record(voucher.getCompanyId(), null, ErpStatus.AuditBizType.VOUCHER, id,
                    ErpStatus.AuditAction.CANCEL, null, voucher);
        }
    }

    public FinAccount account(Long companyId, String code) {
        FinAccount account = accountMapper.selectOne(Wrappers.<FinAccount>lambdaQuery()
                .eq(FinAccount::getCompanyId, companyId)
                .eq(FinAccount::getCode, code)
                .eq(FinAccount::getStatus, 1)
                .last("LIMIT 1"));
        if (account == null) {
            throw new ServiceException("会计科目[" + code + "]未配置");
        }
        if (!Integer.valueOf(1).equals(account.getIsLeaf())) {
            throw new ServiceException("会计科目[" + code + "]不是末级科目");
        }
        return account;
    }

    /**
     * 按记账规则取科目，规则未配置时回退到系统默认科目。
     */
    public FinAccount ruleAccount(Long companyId, Integer bizType, boolean debit, String fallbackCode) {
        FinRule rule = ruleMapper.selectOne(Wrappers.<FinRule>lambdaQuery()
                .eq(FinRule::getCompanyId, companyId)
                .eq(FinRule::getBizType, bizType)
                .eq(FinRule::getStatus, 1)
                .last("LIMIT 1"));
        Long accountId = rule == null ? null : (debit ? rule.getDebitAccountId() : rule.getCreditAccountId());
        return accountId == null ? account(companyId, fallbackCode) : accountById(companyId, accountId);
    }

    public FinVoucher findBySource(Integer sourceType, Long sourceId) {
        return voucherMapper.selectOne(Wrappers.<FinVoucher>lambdaQuery()
                .eq(FinVoucher::getSourceType, sourceType)
                .eq(FinVoucher::getSourceId, sourceId)
                .ne(FinVoucher::getStatus, ErpStatus.Voucher.REVERSED)
                .orderByDesc(FinVoucher::getId)
                .last("LIMIT 1"));
    }

    private FinAccount accountById(Long companyId, Long id) {
        FinAccount account = accountMapper.selectById(id);
        if (account == null || !companyId.equals(account.getCompanyId())
                || !Integer.valueOf(1).equals(account.getStatus())) {
            throw new ServiceException("记账规则引用的会计科目不存在或已停用");
        }
        if (!Integer.valueOf(1).equals(account.getIsLeaf())) {
            throw new ServiceException("记账规则引用的会计科目不是末级科目");
        }
        return account;
    }

    private FinPeriod ensurePeriod(Long companyId, String period) {
        FinPeriod finPeriod = periodMapper.selectOne(Wrappers.<FinPeriod>lambdaQuery()
                .eq(FinPeriod::getCompanyId, companyId)
                .eq(FinPeriod::getPeriod, period)
                .last("LIMIT 1"));
        if (finPeriod != null) {
            return finPeriod;
        }
        FinPeriod created = new FinPeriod();
        created.setId(IdWorker.getId());
        created.setCompanyId(companyId);
        created.setPeriod(period);
        created.setStatus(ErpStatus.FinancePeriod.OPEN);
        created.setCreateUser(AuthUtil.getUserId());
        created.setUpdateUser(AuthUtil.getUserId());
        periodMapper.insertIfAbsent(created);
        FinPeriod saved = periodMapper.selectOne(Wrappers.<FinPeriod>lambdaQuery()
                .eq(FinPeriod::getCompanyId, companyId)
                .eq(FinPeriod::getPeriod, period)
                .last("LIMIT 1"));
        if (saved == null) {
            throw new ServiceException("会计期间创建失败");
        }
        return saved;
    }
}

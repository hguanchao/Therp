package com.th.erp.biz.finance.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.th.common.core.exception.ServiceException;
import com.th.erp.biz.finance.mapper.FinAccountMapper;
import com.th.erp.biz.finance.mapper.FinPeriodMapper;
import com.th.erp.biz.finance.mapper.FinRuleMapper;
import com.th.erp.biz.finance.mapper.FinVoucherLineMapper;
import com.th.erp.biz.finance.mapper.FinVoucherMapper;
import com.th.erp.biz.finance.model.VoucherLineSpec;
import com.th.erp.biz.platform.service.SequenceService;
import com.th.erp.biz.platform.service.ErpConfigService;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.finance.entity.FinAccount;
import com.th.erp.api.finance.entity.FinPeriod;
import com.th.erp.api.finance.entity.FinRule;
import com.th.erp.api.finance.entity.FinVoucher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VoucherServiceBalanceTest {

    @Mock
    private FinVoucherMapper voucherMapper;
    @Mock
    private FinVoucherLineMapper voucherLineMapper;
    @Mock
    private FinAccountMapper accountMapper;
    @Mock
    private FinPeriodMapper periodMapper;
    @Mock
    private FinRuleMapper ruleMapper;
    @Mock
    private SequenceService sequenceService;
    @Mock
    private ErpConfigService configService;
    @Mock
    private AuditLogService auditLogService;
    @InjectMocks
    private VoucherService voucherService;

    @Test
    void rejectsUnbalancedVoucher() {
        List<VoucherLineSpec> lines = List.of(
                new VoucherLineSpec(IdWorker.getId(), "借方", BigDecimal.TEN, BigDecimal.ZERO, null, null),
                new VoucherLineSpec(IdWorker.getId(), "贷方", BigDecimal.ZERO, BigDecimal.ONE, null, null));
        assertThrows(ServiceException.class,
                () -> voucherService.generate(1L, new Date(), 1, 1L, lines));
    }

    @Test
    void rejectsUnconfiguredAccount() {
        assertThrows(ServiceException.class, () -> voucherService.account(1L, "1405"));
    }

    @Test
    void usesConfiguredBookkeepingRuleAccount() {
        FinRule rule = new FinRule();
        rule.setDebitAccountId(20L);
        rule.setCreditAccountId(21L);
        when(ruleMapper.selectOne(any())).thenReturn(rule);
        FinAccount account = new FinAccount();
        account.setId(20L);
        account.setCompanyId(1L);
        account.setStatus(1);
        account.setIsLeaf(1);
        when(accountMapper.selectById(20L)).thenReturn(account);

        FinAccount result = voucherService.ruleAccount(
                1L, ErpStatus.FinRuleBizType.PURCHASE, true, ErpStatus.AccountCode.INVENTORY);

        assertEquals(20L, result.getId());
        verify(accountMapper).selectById(20L);
    }

    @Test
    void keepsGeneratedVoucherDraftWhenAutoPostDisabled() {
        FinPeriod period = new FinPeriod();
        period.setStatus(ErpStatus.FinancePeriod.OPEN);
        when(periodMapper.selectOne(any())).thenReturn(period);
        when(sequenceService.nextNo(any(), any(), anyString(), anyString(), anyString(), anyInt()))
                .thenReturn("记-001");
        when(configService.bool("ERP_VOUCHER_AUTO_POST", true)).thenReturn(false);

        voucherService.generate(1L, new Date(), ErpStatus.VoucherSource.PURCHASE_RECEIPT, 1L, List.of(
                new VoucherLineSpec(10L, "借方", BigDecimal.TEN, BigDecimal.ZERO, null, null),
                new VoucherLineSpec(11L, "贷方", BigDecimal.ZERO, BigDecimal.TEN, null, null)));

        org.mockito.ArgumentCaptor<FinVoucher> captor =
                org.mockito.ArgumentCaptor.forClass(FinVoucher.class);
        verify(voucherMapper).insert(captor.capture());
        assertEquals(ErpStatus.Voucher.DRAFT, captor.getValue().getStatus());
    }
}

package com.th.erp.biz.finance.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.th.common.core.exception.ServiceException;
import com.th.erp.biz.finance.mapper.FinAccountMapper;
import com.th.erp.biz.finance.mapper.FinPeriodMapper;
import com.th.erp.biz.finance.mapper.FinVoucherLineMapper;
import com.th.erp.biz.finance.mapper.FinVoucherMapper;
import com.th.erp.biz.finance.model.VoucherLineSpec;
import com.th.erp.biz.platform.service.SequenceService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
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
    private SequenceService sequenceService;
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
}

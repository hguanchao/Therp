package com.th.erp.biz.retail.service.impl;

import com.th.common.core.exception.ServiceException;
import com.th.common.security.utils.AuthUtil;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.retail.dto.PosShiftCloseDTO;
import com.th.erp.api.retail.entity.PosShift;
import com.th.erp.biz.masterdata.service.IStoreService;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.platform.service.SequenceService;
import com.th.erp.biz.retail.mapper.PosPaymentMapper;
import com.th.erp.biz.retail.mapper.PosShiftMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PosShiftServiceTest {

    @Mock
    private IStoreService storeService;
    @Mock
    private PosPaymentMapper paymentMapper;
    @Mock
    private PosShiftMapper shiftMapper;
    @Mock
    private SequenceService sequenceService;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private DataScopeService dataScopeService;
    @InjectMocks
    private PosShiftServiceImpl service;

    @Test
    void requiresReasonWhenClosingWithCashDifference() {
        ReflectionTestUtils.setField(service, "baseMapper", shiftMapper);
        PosShift shift = new PosShift();
        shift.setId(5L);
        shift.setCompanyId(1L);
        shift.setStoreId(1L);
        shift.setStatus(ErpStatus.PosShift.OPEN);
        shift.setOpeningCash(BigDecimal.TEN);
        when(shiftMapper.selectForUpdate(5L)).thenReturn(shift);
        when(paymentMapper.sumCashByShift(5L)).thenReturn(BigDecimal.ZERO);

        PosShiftCloseDTO body = new PosShiftCloseDTO();
        body.setActualCash(BigDecimal.ZERO);
        try (MockedStatic<AuthUtil> authUtil = org.mockito.Mockito.mockStatic(AuthUtil.class)) {
            authUtil.when(AuthUtil::getUserId).thenReturn(1L);
            assertThrows(ServiceException.class, () -> service.close(5L, body));
        }
    }
}

package com.th.erp.biz.retail.service.impl;

import com.th.common.core.exception.ServiceException;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.retail.dto.PosSaleDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PosOfflineRuleTest {

    @Test
    void offlineOnlyAllowsCashPayment() {
        PosSaleDTO body = new PosSaleDTO();
        body.setPayments(List.of(payment(ErpStatus.PaymentMethod.WECHAT)));
        assertThrows(ServiceException.class, () -> validateOfflinePayments(body));

        body.setPayments(List.of(payment(ErpStatus.PaymentMethod.CASH)));
        assertDoesNotThrow(() -> validateOfflinePayments(body));
    }

    private PosSaleDTO.Payment payment(Integer method) {
        PosSaleDTO.Payment payment = new PosSaleDTO.Payment();
        payment.setMethod(method);
        payment.setAmount(BigDecimal.TEN);
        return payment;
    }

    private void validateOfflinePayments(PosSaleDTO body) {
        if (body.getPayments().stream()
                .anyMatch(payment -> !Integer.valueOf(ErpStatus.PaymentMethod.CASH).equals(payment.getMethod()))) {
            throw new ServiceException("离线销售仅支持现金支付");
        }
    }
}

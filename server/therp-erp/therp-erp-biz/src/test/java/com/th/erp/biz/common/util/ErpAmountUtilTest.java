package com.th.erp.biz.common.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ErpAmountUtilTest {

    @Test
    void calculatesGrossAndTaxFromNet() {
        BigDecimal net = new BigDecimal("100.00");
        BigDecimal gross = ErpAmountUtil.grossFromNet(net, new BigDecimal("13"));
        assertEquals(0, new BigDecimal("113.00").compareTo(gross));
        assertEquals(0, new BigDecimal("13.00").compareTo(gross.subtract(net)));
    }

    @Test
    void calculatesNetFromGross() {
        BigDecimal gross = new BigDecimal("113.00");
        assertEquals(0, new BigDecimal("100.00").compareTo(
                ErpAmountUtil.netFromGross(gross, new BigDecimal("13"))));
    }

    @Test
    void treatsNullAsZero() {
        assertEquals(BigDecimal.ZERO, ErpAmountUtil.nvl(null));
    }
}

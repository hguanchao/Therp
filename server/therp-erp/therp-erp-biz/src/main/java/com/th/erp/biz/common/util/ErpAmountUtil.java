package com.th.erp.biz.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * ERP 金额、税额与成本计算
 */
public final class ErpAmountUtil {

    public static final int SCALE = 4;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private ErpAmountUtil() {
    }

    public static BigDecimal amount(BigDecimal qty, BigDecimal price) {
        return nvl(qty).multiply(nvl(price)).setScale(SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 不含税金额转含税金额
     */
    public static BigDecimal grossFromNet(BigDecimal net, BigDecimal taxRate) {
        return nvl(net).multiply(HUNDRED.add(nvl(taxRate))).divide(HUNDRED, SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 含税金额转不含税金额
     */
    public static BigDecimal netFromGross(BigDecimal gross, BigDecimal taxRate) {
        return nvl(gross).multiply(HUNDRED).divide(HUNDRED.add(nvl(taxRate)), SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal taxFromGross(BigDecimal gross, BigDecimal taxRate) {
        return nvl(gross).subtract(netFromGross(gross, taxRate)).setScale(SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal unitCost(BigDecimal amount, BigDecimal qty) {
        if (qty == null || qty.signum() == 0) {
            return BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);
        }
        return nvl(amount).divide(qty, SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}

package com.th.erp.biz.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * ERP 金额、税额与成本计算
 */
public final class AmountUtil {

    public static final int SCALE = 4;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private AmountUtil() {
    }

    /**
     * 按数量与单价计算金额。
     *
     * @param qty   数量，为 null 时按 0 处理
     * @param price 单价，为 null 时按 0 处理
     * @return 金额，保留 4 位小数并四舍五入
     */
    public static BigDecimal amount(BigDecimal qty, BigDecimal price) {
        return nvl(qty).multiply(nvl(price)).setScale(SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 不含税金额转含税金额
     *
     * @param net     不含税金额，为 null 时按 0 处理
     * @param taxRate 税率（百分数，如 13 表示 13%），为 null 时按 0 处理
     * @return 含税金额，保留 4 位小数并四舍五入
     */
    public static BigDecimal grossFromNet(BigDecimal net, BigDecimal taxRate) {
        return nvl(net).multiply(HUNDRED.add(nvl(taxRate))).divide(HUNDRED, SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 含税金额转不含税金额
     *
     * @param gross   含税金额，为 null 时按 0 处理
     * @param taxRate 税率（百分数，如 13 表示 13%），为 null 时按 0 处理
     * @return 不含税金额，保留 4 位小数并四舍五入
     */
    public static BigDecimal netFromGross(BigDecimal gross, BigDecimal taxRate) {
        return nvl(gross).multiply(HUNDRED).divide(HUNDRED.add(nvl(taxRate)), SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 从含税金额中拆分税额。
     *
     * @param gross   含税金额，为 null 时按 0 处理
     * @param taxRate 税率（百分数，如 13 表示 13%），为 null 时按 0 处理
     * @return 税额，保留 4 位小数并四舍五入
     */
    public static BigDecimal taxFromGross(BigDecimal gross, BigDecimal taxRate) {
        return nvl(gross).subtract(netFromGross(gross, taxRate)).setScale(SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 按金额与数量计算单位成本。
     *
     * @param amount 金额，为 null 时按 0 处理
     * @param qty    数量，为 null 或 0 时返回 0
     * @return 单位成本，保留 4 位小数并四舍五入
     */
    public static BigDecimal unitCost(BigDecimal amount, BigDecimal qty) {
        if (qty == null || qty.signum() == 0) {
            return BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);
        }
        return nvl(amount).divide(qty, SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 金额空值归零。
     *
     * @param value 金额
     * @return 原金额，为 null 时返回 0
     */
    public static BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}

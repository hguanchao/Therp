package com.th.erp.biz.finance.model;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * 凭证行生成参数
 */
@Schema(description = "凭证行生成参数")
public record VoucherLineSpec(Long accountId, String summary, BigDecimal debit,
                              BigDecimal credit, Long storeId, Long productId) {
}

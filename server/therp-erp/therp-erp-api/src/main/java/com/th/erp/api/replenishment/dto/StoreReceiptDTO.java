package com.th.erp.api.replenishment.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 门店收货单编辑参数
 */
@Data
public class StoreReceiptDTO {

    private Long id;

    @NotNull(message = "所属公司不能为空")
    private Long companyId;

    @NotNull(message = "调拨单不能为空")
    private Long transferId;

    @NotNull(message = "收货日期不能为空")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date receiptDate;

    private String remark;

    @Valid
    @NotEmpty(message = "收货明细不能为空")
    private List<Line> lines;

    @Data
    public static class Line {

        @NotNull(message = "调拨明细不能为空")
        private Long transferLineId;

        @NotNull(message = "实收数量不能为空")
        @DecimalMin(value = "0", message = "实收数量不能小于0")
        private BigDecimal qty;

        private Integer diffReason;
    }
}

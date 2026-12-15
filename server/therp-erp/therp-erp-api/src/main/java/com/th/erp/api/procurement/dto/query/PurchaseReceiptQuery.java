package com.th.erp.api.procurement.dto.query;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 采购收货单查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "采购Receipt")
public class PurchaseReceiptQuery extends Query {

    @Schema(description = "公司id")
    private Long companyId;
    @Schema(description = "orderid")
    private Long orderId;

    @Schema(description = "供应商id")
    private Long supplierId;

    @Schema(description = "商品id")
    private Long productId;
    @Schema(description = "仓库id")
    private Long warehouseId;
    @Schema(description = "receipt编号")
    private String receiptNo;
    @Schema(description = "状态")
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "开始日期")
    private Date startDate;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "结束日期")
    private Date endDate;
}

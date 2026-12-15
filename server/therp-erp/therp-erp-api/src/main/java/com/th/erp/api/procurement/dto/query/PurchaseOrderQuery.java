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
 * 采购订单查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "采购订单")
public class PurchaseOrderQuery extends Query {

    @Schema(description = "公司id")
    private Long companyId;

    @Schema(description = "供应商id")
    private Long supplierId;

    @Schema(description = "仓库id")
    private Long warehouseId;

    @Schema(description = "商品id")
    private Long productId;

    @Schema(description = "order编号")
    private String orderNo;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "开始日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date startDate;

    @Schema(description = "结束日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date endDate;
}

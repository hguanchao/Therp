package com.th.erp.api.replenishment.dto.query;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import com.th.common.jdbc.provider.Query;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 门店收货查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "门店收货单")
public class StoreReceiptQuery extends Query {

    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "门店id")
    private Long storeId;
    @Schema(description = "调拨单id")
    private Long transferId;
    @Schema(description = "门店收货单号")
    private String receiptNo;
    @Schema(description = "收货状态 1=草稿 2=已确认 3=已取消 4=差异待审批")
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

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
 * 补货申请查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "门店补货申请")
public class ReplenishmentRequestQuery extends Query {

    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "门店id")
    private Long storeId;
    @Schema(description = "补货申请单号")
    private String requestNo;
    @Schema(description = "补货状态 1=草稿 2=已提交 3=已审批 4=已驳回 5=已分配 6=已发货 7=已收货 8=已关闭 9=已取消")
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

package com.th.erp.api.reporting.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Date;
import java.util.Set;

/**
 * 报表查询条件
 */
@Data
@Schema(description = "报表查询条件")
public class ReportQuery {

    @Schema(description = "报表类型")
    private Integer reportType;

    @JsonIgnore
    @Schema(description = "可见公司id集合")
    private Set<Long> allowedCompanyIds;

    @JsonIgnore
    @Schema(description = "可见门店id集合")
    private Set<Long> allowedStoreIds;

    @JsonIgnore
    @Schema(description = "导出查询行数上限")
    private Integer limit;

    @Schema(description = "所属公司id")
    private Long companyId;

    @Schema(description = "门店id")
    private Long storeId;
    @Schema(description = "商品id")
    private Long productId;

    @Schema(description = "商品品类")
    private String category;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "开始日期")
    private Date startDate;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "结束日期")
    private Date endDate;

    @Schema(description = "仅效期预警")
    private Boolean expiryWarnOnly;
    @Schema(description = "仅差异")
    private Boolean diffOnly;
}

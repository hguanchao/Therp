package com.th.erp.api.retail.dto.query;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import com.th.common.jdbc.provider.Query;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * POS 销售查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "POS 销售单和退货单")
public class PosSaleQuery extends Query {

    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "门店id")
    private Long storeId;
    @Schema(description = "POS班次id")
    private Long shiftId;
    @Schema(description = "用户id")
    private Long userId;
    @Schema(description = "销售或退货单号")
    private String saleNo;
    @Schema(description = "客户端生成的销售唯一标识")
    private String clientSaleId;
    @Schema(description = "单据状态 1=完成 2=部分退货 3=已全部退货 4=已取消")
    private Integer status;
    @Schema(description = "单据类型 1=销售 2=退货")
    private Integer saleType;
    @Schema(description = "离线同步状态 1=待同步 2=已同步 3=库存冲突")
    private Integer syncStatus;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "开始日期")
    private Date startDate;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "结束日期")
    private Date endDate;
}

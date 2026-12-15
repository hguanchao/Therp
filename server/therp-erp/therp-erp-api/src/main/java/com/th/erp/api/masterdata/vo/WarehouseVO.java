package com.th.erp.api.masterdata.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 仓库展示对象
 */
@Data
@Schema(description = "Warehouse")
public class WarehouseVO {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "公司id")
    private Long companyId;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "warehouse类型")
    private Integer warehouseType;

    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "allowNegative库存")
    private Integer allowNegativeStock;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}

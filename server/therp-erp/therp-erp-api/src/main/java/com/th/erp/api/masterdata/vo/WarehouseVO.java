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
@Schema(description = "配送仓和门店仓档案")
public class WarehouseVO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "所属公司id")
    private Long companyId;

    @Schema(description = "仓库编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "仓库类型 1=配送仓 2=门店仓")
    private Integer warehouseType;

    @Schema(description = "所属门店id")
    private Long storeId;

    @Schema(description = "是否允许负库存 0=否 1=是")
    private Integer allowNegativeStock;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}

package com.th.erp.api.masterdata.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 仓库编辑参数
 */
@Data
@Schema(description = "配送仓和门店仓档案")
public class WarehouseDTO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "所属公司id")
    @NotNull(message = "所属公司不能为空")
    private Long companyId;

    @Schema(description = "仓库编码")
    @NotBlank(message = "仓库编码不能为空")
    private String code;

    @Schema(description = "名称")
    @NotBlank(message = "仓库名称不能为空")
    private String name;

    @Schema(description = "仓库类型 1=配送仓 2=门店仓")
    @NotNull(message = "仓库类型不能为空")
    private Integer warehouseType;

    @Schema(description = "所属门店id")
    private Long storeId;

    @Schema(description = "是否允许负库存 0=否 1=是")
    private Integer allowNegativeStock;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    @Schema(description = "地址")
    private String address;
}

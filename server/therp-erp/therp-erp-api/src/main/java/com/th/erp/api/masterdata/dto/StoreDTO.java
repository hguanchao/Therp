package com.th.erp.api.masterdata.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 门店编辑参数
 */
@Data
@Schema(description = "门店档案")
public class StoreDTO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "所属公司id")
    @NotNull(message = "所属公司不能为空")
    private Long companyId;

    @Schema(description = "所属区域id")
    private Long regionId;

    @Schema(description = "门店编码")
    @NotBlank(message = "门店编码不能为空")
    private String code;

    @Schema(description = "名称")
    @NotBlank(message = "门店名称不能为空")
    private String name;

    @Schema(description = "价格组编码")
    private String priceGroup;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "备注")
    private String remark;
}

package com.th.erp.api.masterdata.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 公司编辑参数
 */
@Data
@Schema(description = "公司")
public class CompanyDTO {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "公司编码")
    @NotBlank(message = "公司编码不能为空")
    private String code;

    @Schema(description = "公司名称")
    @NotBlank(message = "公司名称不能为空")
    private String name;

    @Schema(description = "税号")
    private String taxNo;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "备注")
    private String remark;
}

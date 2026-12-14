package com.th.erp.api.masterdata.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品编辑参数
 */
@Data
public class ProductDTO {

    @Schema(description = "商品id")
    private Long id;

    @Schema(description = "商品编码")
    @NotBlank(message = "商品编码不能为空")
    private String code;

    @Schema(description = "商品名称")
    @NotBlank(message = "商品名称不能为空")
    private String name;

    @Schema(description = "通用名")
    private String genericName;

    @Schema(description = "规格")
    private String spec;

    @Schema(description = "剂型")
    private String dosageForm;

    @Schema(description = "生产厂家")
    private String manufacturer;

    @Schema(description = "批准文号")
    private String approvalNo;

    @Schema(description = "处方类型 0=其他 1=处方药 2=非处方药")
    private Integer prescriptionType;

    @Schema(description = "储存条件")
    private String storageCondition;

    @Schema(description = "单位")
    @NotBlank(message = "单位不能为空")
    private String unit;

    @Schema(description = "税率")
    @DecimalMin(value = "0", message = "税率不能小于0")
    @DecimalMax(value = "100", message = "税率不能大于100")
    private BigDecimal taxRate;

    @Schema(description = "是否批次管理 0=否 1=是")
    private Integer batchManaged;

    @Schema(description = "效期预警天数")
    @Min(value = 0, message = "效期预警天数不能小于0")
    private Integer expiryWarnDays;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    @Schema(description = "备注")
    private String remark;
}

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
@Schema(description = "商品档案")
public class ProductDTO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "商品编码")
    @NotBlank(message = "商品编码不能为空")
    private String code;

    @Schema(description = "名称")
    @NotBlank(message = "商品名称不能为空")
    private String name;

    @Schema(description = "商品品类")
    private String category;

    @Schema(description = "商品通用名")
    private String genericName;

    @Schema(description = "商品规格")
    private String spec;

    @Schema(description = "药品剂型")
    private String dosageForm;

    @Schema(description = "生产厂家")
    private String manufacturer;

    @Schema(description = "药品批准文号")
    private String approvalNo;

    @Schema(description = "处方类型 0=其他 1=处方药 2=非处方药")
    private Integer prescriptionType;

    @Schema(description = "商品储存条件")
    private String storageCondition;

    @Schema(description = "商品基本单位")
    @NotBlank(message = "单位不能为空")
    private String unit;

    @Schema(description = "税率百分比")
    @DecimalMin(value = "0", message = "税率不能小于0")
    @DecimalMax(value = "100", message = "税率不能大于100")
    private BigDecimal taxRate;

    @Schema(description = "是否启用批次管理 0=否 1=是")
    private Integer batchManaged;

    @Schema(description = "效期预警提前天数")
    @Min(value = 0, message = "效期预警天数不能小于0")
    private Integer expiryWarnDays;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    @Schema(description = "备注")
    private String remark;
}

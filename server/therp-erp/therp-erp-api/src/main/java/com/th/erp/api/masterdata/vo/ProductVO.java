package com.th.erp.api.masterdata.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品展示对象
 */
@Data
public class ProductVO {

    @Schema(description = "商品id")
    private Long id;

    @Schema(description = "商品编码")
    private String code;

    @Schema(description = "商品名称")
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
    private String unit;

    @Schema(description = "税率")
    private BigDecimal taxRate;

    @Schema(description = "是否批次管理 0=否 1=是")
    private Integer batchManaged;

    @Schema(description = "效期预警天数")
    private Integer expiryWarnDays;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}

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
@Schema(description = "商品")
public class ProductVO {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "商品品类")
    private String category;

    @Schema(description = "generic名称")
    private String genericName;

    @Schema(description = "spec")
    private String spec;

    @Schema(description = "dosageForm")
    private String dosageForm;

    @Schema(description = "manufacturer")
    private String manufacturer;

    @Schema(description = "approval编号")
    private String approvalNo;

    @Schema(description = "prescription类型")
    private Integer prescriptionType;

    @Schema(description = "storageCondition")
    private String storageCondition;

    @Schema(description = "unit")
    private String unit;

    @Schema(description = "税率")
    private BigDecimal taxRate;

    @Schema(description = "batchManaged")
    private Integer batchManaged;

    @Schema(description = "expiryWarnDays")
    private Integer expiryWarnDays;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}

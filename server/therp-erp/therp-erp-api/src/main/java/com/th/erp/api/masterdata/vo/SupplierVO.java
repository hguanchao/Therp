package com.th.erp.api.masterdata.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 供应商展示对象
 */
@Data
@Schema(description = "供应商档案")
public class SupplierVO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "供应商编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "纳税人识别号")
    private String taxNo;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "账期天数")
    private Integer paymentDays;

    @Schema(description = "供应商资质有效期至")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date qualificationExpiryDate;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}

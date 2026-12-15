package com.th.erp.api.masterdata.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 供应商编辑参数
 */
@Data
@Schema(description = "供应商档案")
public class SupplierDTO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "供应商编码")
    @NotBlank(message = "供应商编码不能为空")
    private String code;

    @Schema(description = "名称")
    @NotBlank(message = "供应商名称不能为空")
    private String name;

    @Schema(description = "纳税人识别号")
    private String taxNo;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "账期天数")
    @Min(value = 0, message = "账期天数不能小于0")
    private Integer paymentDays;

    @Schema(description = "供应商资质有效期至")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date qualificationExpiryDate;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "备注")
    private String remark;
}

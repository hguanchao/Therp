package com.th.erp.api.masterdata.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 公司展示对象
 */
@Data
@Schema(description = "公司档案")
public class CompanyVO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "公司编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "纳税人识别号")
    private String taxNo;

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

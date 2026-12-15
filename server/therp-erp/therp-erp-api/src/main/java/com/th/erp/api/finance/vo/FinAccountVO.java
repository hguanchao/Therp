package com.th.erp.api.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.util.Date;

/**
 * 会计科目展示对象
 */
@Data
@Schema(description = "会计科目")
public class FinAccountVO {

    @Schema(description = "主键id")
    private Long id;
    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "会计科目编码")
    private String code;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "科目类别 1=资产 2=负债 3=权益 4=成本 5=损益")
    private Integer category;
    @Schema(description = "余额方向 1=借方 2=贷方")
    private Integer direction;
    @Schema(description = "是否末级科目 0=否 1=是")
    private Integer isLeaf;
    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "创建时间")
    private Date createTime;
}

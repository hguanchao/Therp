package com.th.erp.api.finance.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.util.Date;

/**
 * 会计科目展示对象
 */
@Data
public class FinAccountVO {

    private Long id;
    private Long companyId;
    private String code;
    private String name;
    private Integer category;
    private Integer direction;
    private Integer isLeaf;
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}

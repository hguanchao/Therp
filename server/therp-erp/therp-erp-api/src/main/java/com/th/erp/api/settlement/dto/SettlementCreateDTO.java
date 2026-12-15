package com.th.erp.api.settlement.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 日结创建参数
 */
@Data
@Schema(description = "SettlementCreate")
public class SettlementCreateDTO {

    @NotNull(message = "门店不能为空")
    @Schema(description = "门店id")
    private Long storeId;

    @NotNull(message = "业务日期不能为空")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "业务日期")
    private Date bizDate;
}

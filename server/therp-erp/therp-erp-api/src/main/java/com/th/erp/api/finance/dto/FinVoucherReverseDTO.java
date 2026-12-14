package com.th.erp.api.finance.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 凭证红冲参数
 */
@Data
public class FinVoucherReverseDTO {

    @NotBlank(message = "红冲原因不能为空")
    private String reason;
}

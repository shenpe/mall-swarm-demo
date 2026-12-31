package com.macro.mall.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 发票申请资格规则计算结果
 */
@Getter
@Setter
public class InvoiceEligibilityRuleResult {
    @Schema(title = "是否可申请发票", required = true)
    private Boolean eligible;
    @Schema(title = "原因编码：ELIGIBLE/EXPIRED/UNPAID/UNSUPPORTED_STATUS", required = true)
    private String reasonCode;
    @Schema(title = "原因说明", required = true)
    private String reasonMessage;
    @Schema(title = "发票申请截止时间，格式 yyyy-MM-dd HH:mm:ss，无截止时间时为空")
    private String deadline;
}

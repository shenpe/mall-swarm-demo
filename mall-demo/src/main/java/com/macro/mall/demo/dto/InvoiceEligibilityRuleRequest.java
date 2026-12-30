package com.macro.mall.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 发票申请资格规则计算请求参数
 * 由 mall-portal 通过 Feign 调用传入，仅包含规则计算所需的订单状态与支付时间
 */
@Getter
@Setter
public class InvoiceEligibilityRuleRequest {
    @Schema(title = "订单状态：0->待付款；1->待发货；2->已发货；3->已完成；4->已关闭；5->无效订单", required = true)
    private Integer orderStatus;
    @Schema(title = "支付时间，格式 yyyy-MM-dd HH:mm:ss，未支付类订单可为空")
    private String paymentTime;
}

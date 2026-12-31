package com.macro.mall.demo.service;

import com.macro.mall.demo.dto.InvoiceEligibilityRuleRequest;
import com.macro.mall.demo.dto.InvoiceEligibilityRuleResult;

/**
 * 发票申请资格规则计算服务
 */
public interface InvoiceEligibilityService {

    /**
     * 按订单状态与支付时间计算发票申请资格
     *
     * @param request 规则计算入参
     * @return 资格计算结果
     * @throws IllegalArgumentException 已支付类订单支付时间缺失或无法识别时抛出
     */
    InvoiceEligibilityRuleResult checkEligibility(InvoiceEligibilityRuleRequest request);
}

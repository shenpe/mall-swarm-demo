package com.macro.mall.demo.controller;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.demo.dto.InvoiceEligibilityRuleRequest;
import com.macro.mall.demo.dto.InvoiceEligibilityRuleResult;
import com.macro.mall.demo.service.InvoiceEligibilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 发票申请资格规则计算接口
 * 内部服务间接口，由 mall-portal 通过 Feign 调用，不经过网关对外暴露
 */
@Tag(name = "InvoiceEligibilityController", description = "发票申请资格规则计算接口")
@RestController
@RequestMapping("/invoice/eligibility")
public class InvoiceEligibilityController {

    @Autowired
    private InvoiceEligibilityService invoiceEligibilityService;

    @Operation(summary = "发票申请资格规则计算")
    @PostMapping("/check")
    public CommonResult<InvoiceEligibilityRuleResult> check(@RequestBody InvoiceEligibilityRuleRequest request) {
        try {
            return CommonResult.success(invoiceEligibilityService.checkEligibility(request));
        } catch (IllegalArgumentException e) {
            return CommonResult.failed(e.getMessage());
        }
    }
}

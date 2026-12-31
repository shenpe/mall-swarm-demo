package com.macro.mall.demo.service.impl;

import com.macro.mall.demo.dto.InvoiceEligibilityRuleRequest;
import com.macro.mall.demo.dto.InvoiceEligibilityRuleResult;
import com.macro.mall.demo.service.InvoiceEligibilityService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * 发票申请资格规则计算实现类
 * 纯内存计算，不依赖数据库、缓存或外部服务
 */
@Service
public class InvoiceEligibilityServiceImpl implements InvoiceEligibilityService {

    /**
     * 原因编码：可申请
     */
    public static final String REASON_ELIGIBLE = "ELIGIBLE";
    /**
     * 原因编码：已超过申请期限
     */
    public static final String REASON_EXPIRED = "EXPIRED";
    /**
     * 原因编码：订单未支付或已关闭
     */
    public static final String REASON_UNPAID = "UNPAID";
    /**
     * 原因编码：订单状态不支持申请发票
     */
    public static final String REASON_UNSUPPORTED_STATUS = "UNSUPPORTED_STATUS";

    /**
     * 发票申请期限：支付时间起 30 天
     */
    private static final int APPLY_DEADLINE_DAYS = 30;

    /**
     * 统一时区与时间格式
     */
    private static final ZoneId ZONE_SHANGHAI = ZoneId.of("Asia/Shanghai");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public InvoiceEligibilityRuleResult checkEligibility(InvoiceEligibilityRuleRequest request) {
        if (request == null || request.getOrderStatus() == null) {
            throw new IllegalArgumentException("订单状态不能为空");
        }
        Integer orderStatus = request.getOrderStatus();
        // 状态0-待付款、4-已关闭：未支付类订单，不涉及支付时间
        if (orderStatus == 0 || orderStatus == 4) {
            return buildResult(false, REASON_UNPAID, "订单未支付或已关闭", null);
        }
        // 状态1-待发货、2-已发货、3-已完成：已支付类订单，按支付时间计算 30 天期限
        if (orderStatus == 1 || orderStatus == 2 || orderStatus == 3) {
            LocalDateTime paymentDateTime = parsePaymentTime(request.getPaymentTime());
            LocalDateTime deadline = paymentDateTime.plusDays(APPLY_DEADLINE_DAYS);
            String deadlineText = DATE_TIME_FORMATTER.format(deadline);
            LocalDateTime now = LocalDateTime.now(ZONE_SHANGHAI);
            // 边界时刻（等于截止时间）按包含处理
            if (now.isAfter(deadline)) {
                return buildResult(false, REASON_EXPIRED, "已超过发票申请期限", deadlineText);
            }
            return buildResult(true, REASON_ELIGIBLE, "可申请发票", deadlineText);
        }
        // 状态5-无效订单及其他未定义状态
        return buildResult(false, REASON_UNSUPPORTED_STATUS, "订单状态不支持申请发票", null);
    }

    /**
     * 解析支付时间，缺失或无法识别时抛出异常，避免误判为可申请或已超期
     */
    private LocalDateTime parsePaymentTime(String paymentTime) {
        if (paymentTime == null || paymentTime.trim().isEmpty()) {
            throw new IllegalArgumentException("支付时间缺失，无法计算发票申请资格");
        }
        try {
            return LocalDateTime.parse(paymentTime.trim(), DATE_TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("支付时间格式无法识别，无法计算发票申请资格");
        }
    }

    private InvoiceEligibilityRuleResult buildResult(Boolean eligible, String reasonCode, String reasonMessage, String deadline) {
        InvoiceEligibilityRuleResult result = new InvoiceEligibilityRuleResult();
        result.setEligible(eligible);
        result.setReasonCode(reasonCode);
        result.setReasonMessage(reasonMessage);
        result.setDeadline(deadline);
        return result;
    }
}

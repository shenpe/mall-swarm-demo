package com.macro.mall.demo.service;

import com.macro.mall.demo.dto.InvoiceEligibilityRuleRequest;
import com.macro.mall.demo.dto.InvoiceEligibilityRuleResult;
import com.macro.mall.demo.service.impl.InvoiceEligibilityServiceImpl;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 发票申请资格规则计算单元测试
 */
public class InvoiceEligibilityServiceTest {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final ZoneId ZONE_SHANGHAI = ZoneId.of("Asia/Shanghai");

    private final InvoiceEligibilityService service = new InvoiceEligibilityServiceImpl();

    private InvoiceEligibilityRuleRequest request(Integer orderStatus, String paymentTime) {
        InvoiceEligibilityRuleRequest request = new InvoiceEligibilityRuleRequest();
        request.setOrderStatus(orderStatus);
        request.setPaymentTime(paymentTime);
        return request;
    }

    private String nowMinusDays(int days) {
        return FORMATTER.format(LocalDateTime.now(ZONE_SHANGHAI).minusDays(days));
    }

    @Test
    public void testEligibleWithinDeadline() {
        String paymentTime = nowMinusDays(1);
        for (int status : new int[]{1, 2, 3}) {
            InvoiceEligibilityRuleResult result = service.checkEligibility(request(status, paymentTime));
            assertTrue(result.getEligible());
            assertEquals(InvoiceEligibilityServiceImpl.REASON_ELIGIBLE, result.getReasonCode());
            assertNotNull(result.getReasonMessage());
            assertEquals(FORMATTER.format(LocalDateTime.parse(paymentTime, FORMATTER).plusDays(30)), result.getDeadline());
        }
    }

    @Test
    public void testExpiredBeyondDeadline() {
        String paymentTime = nowMinusDays(31);
        for (int status : new int[]{1, 2, 3}) {
            InvoiceEligibilityRuleResult result = service.checkEligibility(request(status, paymentTime));
            assertFalse(result.getEligible());
            assertEquals(InvoiceEligibilityServiceImpl.REASON_EXPIRED, result.getReasonCode());
            assertEquals(FORMATTER.format(LocalDateTime.parse(paymentTime, FORMATTER).plusDays(30)), result.getDeadline());
        }
    }

    @Test
    public void testUnpaidOrClosed() {
        for (int status : new int[]{0, 4}) {
            InvoiceEligibilityRuleResult result = service.checkEligibility(request(status, null));
            assertFalse(result.getEligible());
            assertEquals(InvoiceEligibilityServiceImpl.REASON_UNPAID, result.getReasonCode());
            assertEquals("订单未支付或已关闭", result.getReasonMessage());
            assertNull(result.getDeadline());
        }
    }

    @Test
    public void testUnsupportedStatus() {
        for (Integer status : new Integer[]{5, 6, -1, null}) {
            if (status == null) {
                assertThrows(IllegalArgumentException.class, () -> service.checkEligibility(request(null, null)));
                continue;
            }
            InvoiceEligibilityRuleResult result = service.checkEligibility(request(status, null));
            assertFalse(result.getEligible());
            assertEquals(InvoiceEligibilityServiceImpl.REASON_UNSUPPORTED_STATUS, result.getReasonCode());
            assertEquals("订单状态不支持申请发票", result.getReasonMessage());
            assertNull(result.getDeadline());
        }
    }

    @Test
    public void testPaidOrderWithMissingOrInvalidPaymentTime() {
        for (int status : new int[]{1, 2, 3}) {
            assertThrows(IllegalArgumentException.class, () -> service.checkEligibility(request(status, null)));
            assertThrows(IllegalArgumentException.class, () -> service.checkEligibility(request(status, "")));
            assertThrows(IllegalArgumentException.class, () -> service.checkEligibility(request(status, "2026/01/01")));
        }
    }
}

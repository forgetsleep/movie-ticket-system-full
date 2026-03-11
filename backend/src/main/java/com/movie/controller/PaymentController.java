package com.movie.controller;

import com.movie.common.result.Result;
import com.movie.domain.vo.OrderVO;
import com.movie.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Payment Controller
 */
@Tag(name = "Payment Management", description = "Payment processing APIs")
@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final OrderService orderService;

    /**
     * Create payment (mock implementation)
     */
    @Operation(summary = "Create payment")
    @PostMapping("/create")
    public Result<Map<String, Object>> createPayment(@RequestBody Map<String, Object> params) {
        String orderNo = (String) params.get("orderNo");
        String payType = (String) params.get("payType");

        // Mock payment creation
        Map<String, Object> result = new HashMap<>();
        result.put("orderNo", orderNo);
        result.put("payType", payType);
        result.put("qrCode", "mock_qr_code_data");

        return Result.success(result);
    }

    /**
     * Get payment status
     */
    @Operation(summary = "Get payment status")
    @GetMapping("/status/{orderNo}")
    public Result<Map<String, Object>> getPaymentStatus(
            @Parameter(description = "Order number") @PathVariable("orderNo") String orderNo
    ) {
        // Get order to check payment status
        OrderVO order = orderService.getOrderByOrderNo(orderNo);

        Map<String, Object> result = new HashMap<>();
        result.put("orderNo", orderNo);
        result.put("status", mapPaymentStatus(order.getStatus()));

        return Result.success(result);
    }

    /**
     * Mock payment success (for testing)
     */
    @Operation(summary = "Mock payment success")
    @PostMapping("/mock-success/{orderNo}")
    public Result<Void> mockPaymentSuccess(
            @Parameter(description = "Order number") @PathVariable("orderNo") String orderNo
    ) {
        // In real implementation, this would be called by payment gateway callback
        // For testing, we'll update order status directly
        orderService.updateOrderStatus(orderNo, 1); // 1 = paid

        return Result.success("Payment successful", null);
    }

    /**
     * Cancel payment
     */
    @Operation(summary = "Cancel payment")
    @PostMapping("/cancel/{orderId}")
    public Result<Void> cancelPayment(
            @Parameter(description = "Order ID") @PathVariable("orderId") Long orderId
    ) {
        orderService.cancelOrder(orderId);
        return Result.success("Payment cancelled", null);
    }

    /**
     * Map order status to payment status
     */
    private String mapPaymentStatus(Integer orderStatus) {
        if (orderStatus == null) return "pending";

        return switch (orderStatus) {
            case 0 -> "pending";      // 待支付
            case 1 -> "success";      // 已支付
            case 2 -> "cancelled";   // 已取消
            case 3 -> "refunded";    // 已退款
            default -> "unknown";
        };
    }
}

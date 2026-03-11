package com.movie.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.result.Result;
import com.movie.common.utils.SecurityUtils;
import com.movie.domain.dto.CreateOrderDTO;
import com.movie.domain.dto.RefundRequestDTO;
import com.movie.domain.vo.OrderVO;
import com.movie.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * Order Controller
 */
@Tag(name = "Order Management", description = "Order management APIs")
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * Create order
     */
    @Operation(summary = "Create order")
    @PostMapping
    public Result<OrderVO> createOrder(@Valid @RequestBody CreateOrderDTO createOrderDTO) {
        Long userId = SecurityUtils.getCurrentUserId();
        OrderVO orderVO = orderService.createOrder(userId, createOrderDTO);
        return Result.success(orderVO);
    }

    /**
     * Get order by order number
     */
    @Operation(summary = "Get order by order number")
    @GetMapping("/order-no/{orderNo}")
    public Result<OrderVO> getOrderByOrderNo(
            @Parameter(description = "Order number") @PathVariable("orderNo") String orderNo
    ) {
        OrderVO orderVO = orderService.getOrderByOrderNo(orderNo);
        return Result.success(orderVO);
    }

    /**
     * Get order detail
     */
    @Operation(summary = "Get order detail")
    @GetMapping("/{id}")
    public Result<OrderVO> getOrderDetail(
            @Parameter(description = "Order ID") @PathVariable("id") Long id
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        OrderVO orderVO = orderService.getOrderDetail(id);
        // Verify order ownership
        if (!orderVO.getUserId().equals(userId)) {
            return Result.forbidden();
        }
        return Result.success(orderVO);
    }

    /**
     * Get user orders
     */
    @Operation(summary = "Get user orders")
    @GetMapping("/my")
    public Page<OrderVO> getUserOrders(
            @Parameter(description = "Page number (default: 1)") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "Page size (default: 10)") @RequestParam(defaultValue = "10") Integer size
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        return orderService.getUserOrders(userId, page, size);
    }

    /**
     * Cancel order
     */
    @Operation(summary = "Cancel order")
    @PostMapping("/{id}/cancel")
    public Result<Void> cancelOrder(
            @Parameter(description = "Order ID") @PathVariable("id") Long id
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        orderService.cancelOrder(userId, id);
        return Result.success("Order cancelled successfully", null);
    }

    /**
     * Request refund
     */
    @Operation(summary = "Request refund")
    @PostMapping("/refund")
    public Result<Void> requestRefund(@RequestBody RefundRequestDTO request) {
        Long userId = SecurityUtils.getCurrentUserId();
        orderService.requestRefund(userId, request);
        return Result.success("Refund request submitted successfully", null);
    }
}

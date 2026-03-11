package com.movie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.domain.dto.CreateOrderDTO;
import com.movie.domain.dto.RefundRequestDTO;
import com.movie.domain.vo.OrderVO;

/**
 * Order Service Interface
 */
public interface OrderService {

    /**
     * Create order
     */
    OrderVO createOrder(Long userId, CreateOrderDTO createOrderDTO);

    /**
     * Get order by order number
     */
    OrderVO getOrderByOrderNo(String orderNo);

    /**
     * Get order detail
     */
    OrderVO getOrderDetail(Long orderId);

    /**
     * Get user orders with pagination
     */
    Page<OrderVO> getUserOrders(Long userId, Integer page, Integer size);

    /**
     * Cancel order
     */
    void cancelOrder(Long userId, Long orderId);

    /**
     * Cancel order by order ID
     */
    void cancelOrder(Long orderId);

    /**
     * Update order status
     */
    void updateOrderStatus(String orderNo, Integer status);

    /**
     * Lock seats (using Redis)
     */
    boolean lockSeats(Long scheduleId, Long userId, java.util.List<String> seatCodes);

    /**
     * Unlock seats
     */
    void unlockSeats(Long scheduleId, java.util.List<String> seatCodes);

    /**
     * Request refund
     */
    void requestRefund(Long userId, RefundRequestDTO request);
}

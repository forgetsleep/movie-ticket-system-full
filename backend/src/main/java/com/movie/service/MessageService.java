package com.movie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.domain.dto.MessageQueryDTO;
import com.movie.domain.dto.SendMessageDTO;
import com.movie.domain.vo.MessageStatisticsVO;
import com.movie.domain.vo.UserMessageVO;

/**
 * Message Service Interface
 */
public interface MessageService {

    /**
     * Get user messages with pagination and filtering
     */
    Page<UserMessageVO> getUserMessages(Long userId, MessageQueryDTO queryDTO);

    /**
     * Get message statistics
     */
    MessageStatisticsVO getMessageStatistics(Long userId);

    /**
     * Get unread message count
     */
    Long getUnreadCount(Long userId);

    /**
     * Mark message as read
     */
    void markAsRead(Long userId, Long messageId);

    /**
     * Mark all messages as read
     */
    void markAllAsRead(Long userId);

    /**
     * Delete message
     */
    void deleteMessage(Long userId, Long messageId);

    /**
     * Send system message (Admin)
     */
    void sendSystemMessage(SendMessageDTO messageDTO);

    /**
     * Send order notification
     */
    void sendOrderMessage(Long userId, Long orderId, String title, String content);

    /**
     * Send coupon notification
     */
    void sendCouponMessage(Long userId, Long couponId, String title, String content);

    /**
     * Send promotion message (batch)
     */
    void sendPromotionMessage(Integer vipLevel, String title, String content);

    /**
     * Send review like notification
     */
    void sendReviewLikeMessage(Long reviewUserId, Long reviewId, String likerUsername, String movieTitle);

    /**
     * Check and send expiring coupon notifications (scheduled task)
     */
    void checkExpiringCoupons();
}

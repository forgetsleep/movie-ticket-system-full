package com.movie.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.result.Result;
import com.movie.common.utils.SecurityUtils;
import com.movie.domain.dto.MessageQueryDTO;
import com.movie.domain.dto.SendMessageDTO;
import com.movie.domain.vo.MessageStatisticsVO;
import com.movie.domain.vo.UserMessageVO;
import com.movie.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * Message Controller
 */
@Tag(name = "Message Management", description = "User message notification APIs")
@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    /**
     * Get user messages with pagination
     */
    @Operation(summary = "Get user messages")
    @GetMapping
    public Result<Page<UserMessageVO>> getUserMessages(MessageQueryDTO queryDTO) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<UserMessageVO> messages = messageService.getUserMessages(userId, queryDTO);
        return Result.success(messages);
    }

    /**
     * Get message statistics
     */
    @Operation(summary = "Get message statistics")
    @GetMapping("/statistics")
    public Result<MessageStatisticsVO> getStatistics() {
        Long userId = SecurityUtils.getCurrentUserId();
        MessageStatisticsVO stats = messageService.getMessageStatistics(userId);
        return Result.success(stats);
    }

    /**
     * Get unread message count
     */
    @Operation(summary = "Get unread count")
    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount() {
        Long userId = SecurityUtils.getCurrentUserId();
        Long count = messageService.getUnreadCount(userId);
        return Result.success(count);
    }

    /**
     * Mark message as read
     */
    @Operation(summary = "Mark message as read")
    @PutMapping("/{messageId}/read")
    public Result<Void> markAsRead(
            @Parameter(description = "Message ID") @PathVariable("messageId") Long messageId
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        messageService.markAsRead(userId, messageId);
        return Result.success("Message marked as read", null);
    }

    /**
     * Mark all messages as read
     */
    @Operation(summary = "Mark all messages as read")
    @PutMapping("/read-all")
    public Result<Void> markAllAsRead() {
        Long userId = SecurityUtils.getCurrentUserId();
        messageService.markAllAsRead(userId);
        return Result.success("All messages marked as read", null);
    }

    /**
     * Delete message
     */
    @Operation(summary = "Delete message")
    @DeleteMapping("/{messageId}")
    public Result<Void> deleteMessage(
            @Parameter(description = "Message ID") @PathVariable("messageId") Long messageId
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        messageService.deleteMessage(userId, messageId);
        return Result.success("Message deleted", null);
    }

    /**
     * Send system message (Admin only)
     */
    @Operation(summary = "Send system message (Admin)")
    @PostMapping("/admin/send")
    public Result<Void> sendSystemMessage(@Valid @RequestBody SendMessageDTO messageDTO) {
        if (!SecurityUtils.isAdmin()) {
            return Result.forbidden();
        }
        messageService.sendSystemMessage(messageDTO);
        return Result.success("System message sent successfully", null);
    }
}

package com.movie.schedule;

import com.movie.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Message Scheduled Tasks
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MessageScheduledTask {

    private final MessageService messageService;

    /**
     * Check expiring coupons daily at 9:00 AM
     */
    @Scheduled(cron = "0 0 9 * * ?")
    public void checkExpiringCoupons() {
        log.info("Starting scheduled task: Check expiring coupons");
        try {
            messageService.checkExpiringCoupons();
            log.info("Completed scheduled task: Check expiring coupons");
        } catch (Exception e) {
            log.error("Error in scheduled task: Check expiring coupons", e);
        }
    }
}

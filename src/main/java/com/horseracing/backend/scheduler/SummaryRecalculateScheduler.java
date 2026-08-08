// com/horseracing/backend/scheduler/SummaryRecalculateScheduler.java
package com.horseracing.backend.scheduler;

import com.horseracing.backend.service.SummaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Tự động tính lại toàn bộ summary_result_year và summary_rank mỗi đêm lúc 3:00 sáng.
 * <p>
 * Cần {@code @EnableScheduling} trên class {@code @SpringBootApplication}
 * hoặc {@code @Configuration} riêng — đã được thêm vào
 * {@link com.horseracing.backend.HorseRacingBackendApplication}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SummaryRecalculateScheduler {

    private final SummaryService summaryService;

    /**
     * Chạy lúc 3:00 sáng mỗi ngày (server timezone).
     * Cron: giây phút giờ ngày tháng weekday
     */
    @Scheduled(cron = "0 0 3 * * *")
    public void scheduledRecalculate() {
        log.info("Scheduled: bắt đầu tính lại summary...");
        try {
            summaryService.recalculateAll();
            log.info("Scheduled: tính lại summary thành công.");
        } catch (Exception e) {
            log.error("Scheduled recalculate thất bại", e);
            // KHÔNG rethrow — tránh crash scheduler của Spring
        }
    }
}

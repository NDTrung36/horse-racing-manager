// com/horseracing/backend/controller/web/SummaryWebController.java
package com.horseracing.backend.controller.web;

import com.horseracing.backend.dto.web.SummaryRankDto;
import com.horseracing.backend.dto.web.SummaryResultYearDto;
import com.horseracing.backend.service.SummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Web API controller cho tính năng tổng hợp thống kê (summary).
 * <p>
 * Endpoints:
 * <ul>
 *   <li>POST /api/summary/recalculate — trigger tính lại toàn bộ</li>
 *   <li>GET  /api/summary/result-year?defineId=&defineType=&year= — tra cứu theo năm</li>
 *   <li>GET  /api/summary/rank?type= — tra cứu xếp hạng theo loại entity</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/summary")
@RequiredArgsConstructor
public class SummaryWebController {

    private final SummaryService summaryService;

    /**
     * POST /api/summary/recalculate
     * Trigger tính lại toàn bộ summary từ dữ liệu race_detail hiện có.
     * Chạy synchronous — nếu cần async thêm @Async sau khi xác nhận chạy đúng.
     */
    @PostMapping("/recalculate")
    public ResponseEntity<String> recalculate() {
        summaryService.recalculateAll();
        return ResponseEntity.ok("Tính lại summary hoàn tất.");
    }

    /**
     * GET /api/summary/result-year?defineId=xxx&defineType=1&year=2026
     * Lấy thống kê theo năm cho 1 thực thể cụ thể.
     *
     * @param defineId   ID thực thể (bắt buộc)
     * @param defineType loại thực thể: 1=horse, 2=jockey, 3=trainer, 4=owner (bắt buộc)
     * @param year       năm (tùy chọn — bỏ qua để lấy tất cả các năm)
     */
    @GetMapping("/result-year")
    public ResponseEntity<List<SummaryResultYearDto>> getResultYear(
            @RequestParam String defineId,
            @RequestParam Integer defineType,
            @RequestParam(required = false) Integer year) {
        return ResponseEntity.ok(summaryService.getResultYear(defineId, defineType, year));
    }

    /**
     * GET /api/summary/rank?type=jockey
     * Lấy summary rank theo loại entity.
     *
     * @param type "horse" | "jockey" | "trainer" | "owner" (tùy chọn — bỏ qua để lấy tất cả)
     */
    @GetMapping("/rank")
    public ResponseEntity<List<SummaryRankDto>> getRank(
            @RequestParam(required = false) String type) {
        return ResponseEntity.ok(summaryService.getRank(type));
    }
}

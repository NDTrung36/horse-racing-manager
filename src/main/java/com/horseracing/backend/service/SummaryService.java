// com/horseracing/backend/service/SummaryService.java
package com.horseracing.backend.service;

import com.horseracing.backend.dto.web.SummaryRankDto;
import com.horseracing.backend.dto.web.SummaryResultYearDto;

import java.util.List;

/**
 * Interface định nghĩa các dịch vụ tổng hợp thống kê (summary).
 * <p>
 * Hai bảng được quản lý:
 * <ul>
 *   <li>{@code summary_result_year} — kết quả theo năm của mỗi thực thể, phân theo khu vực</li>
 *   <li>{@code summary_rank} — xếp hạng tổng hợp (win count / top3 count) theo loại entity</li>
 * </ul>
 */
public interface SummaryService {

    /**
     * Tính lại TOÀN BỘ summary_result_year và summary_rank từ dữ liệu race_detail hiện có.
     * Chiến lược: DELETE ALL → INSERT lại.
     * Dùng cho cả Scheduled job lẫn manual API trigger.
     */
    void recalculateAll();

    /**
     * Incremental update: cập nhật thống kê cho 1 thực thể cụ thể trong 1 năm.
     * Upsert theo unique key (defineId, defineType, yearNum, areaType).
     *
     * @param defineId      ID thực thể (horseId/jockeyId/trainerId/ownerId)
     * @param defineType    1=horse, 2=jockey, 3=trainer, 4=owner
     * @param yearNum       năm thống kê
     * @param areaType      0=trung ương, 1=địa phương
     * @param result1st     số lần về nhất
     * @param result2nd     số lần về nhì
     * @param result3rd     số lần về ba
     * @param resultOther   số lần xếp hạng khác
     * @param totalTimeRace tổng số lần xuất phát
     */
    void updateForEntity(String defineId, int defineType, int yearNum, int areaType,
                         int result1st, int result2nd, int result3rd,
                         int resultOther, int totalTimeRace);

    /**
     * Lấy thống kê theo năm cho 1 thực thể cụ thể.
     *
     * @param defineId   ID thực thể
     * @param defineType 1=horse, 2=jockey, 3=trainer, 4=owner
     * @param year       năm cụ thể (null = trả tất cả các năm)
     * @return danh sách DTO thống kê
     */
    List<SummaryResultYearDto> getResultYear(String defineId, Integer defineType, Integer year);

    /**
     * Lấy summary rank theo loại entity.
     *
     * @param type "horse" | "jockey" | "trainer" | "owner" | null (null = trả tất cả)
     * @return danh sách DTO rank
     */
    List<SummaryRankDto> getRank(String type);
}

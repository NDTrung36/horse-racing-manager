package com.horseracing.backend.service;

import com.horseracing.backend.dto.app.JockeyResponseDto;
import com.horseracing.backend.dto.app.JockeySaveRequestDto;
import com.horseracing.backend.dto.web.JockeyHistoryRequestDto;
import com.horseracing.backend.dto.web.JockeyHistoryResponseDto;
import com.horseracing.backend.dto.web.JockeySearchRequestDto;
import com.horseracing.backend.dto.web.JockeySearchResponseDto;

/**
 * Interface định nghĩa các dịch vụ (Service) quản lý Kỵ sĩ (Jockey).
 */
public interface JockeyService {

    /**
     * Thêm mới hoặc cập nhật thông tin kỵ sĩ (Upsert).
     *
     * @param dto Dữ liệu kỵ sĩ cần lưu
     * @return DTO thông tin kỵ sĩ đã lưu
     */
    JockeyResponseDto save(JockeySaveRequestDto dto);

    /**
     * Tìm kiếm thông tin kỵ sĩ theo mã jockeyId.
     *
     * @param jockeyId Mã kỵ sĩ
     * @return DTO kỵ sĩ cho Web
     */
    com.horseracing.backend.dto.web.JockeyResponseDto findByJockeyId(String jockeyId);

    /**
     * Tìm kiếm danh sách kỵ sĩ theo tên hoặc nơi sinh (có phân trang).
     *
     * @param request Tiêu chí tìm kiếm và tham số phân trang
     * @return Danh sách kỵ sĩ thỏa điều kiện tìm kiếm
     */
    JockeySearchResponseDto searchJockeys(JockeySearchRequestDto request);

    /**
     * Lấy lịch sử đua và thống kê tỷ lệ thắng của kỵ sĩ.
     *
     * @param request Chứa jockeyId và thông tin phân trang
     * @return Kết quả thống kê thành tích thi đấu của kỵ sĩ
     */
    JockeyHistoryResponseDto getJockeyHistory(JockeyHistoryRequestDto request);
}


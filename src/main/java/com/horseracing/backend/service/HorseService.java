package com.horseracing.backend.service;

import com.horseracing.backend.dto.app.HorseResponseDto;
import com.horseracing.backend.dto.app.HorseSaveRequestDto;
import com.horseracing.backend.dto.web.HorseHistoryRequestDto;
import com.horseracing.backend.dto.web.HorseHistoryResponseDto;

/**
 * Interface định nghĩa các dịch vụ (Service) quản lý Ngựa (Horse).
 */
public interface HorseService {

    /**
     * Thêm mới hoặc cập nhật thông tin con ngựa (Upsert).
     *
     * @param dto Dữ liệu ngựa cần lưu từ Request
     * @return Thông tin ngựa đã lưu dạng DTO cho App
     */
    HorseResponseDto save(HorseSaveRequestDto dto);

    /**
     * Tìm kiếm thông tin chi tiết ngựa theo mã horseId.
     *
     * @param horseId Mã định danh con ngựa
     * @return Thông tin ngựa dạng DTO cho Web
     */
    com.horseracing.backend.dto.web.HorseResponseDto findByHorseId(String horseId);

    /**
     * Truy vấn lịch sử thi đấu và thống kê thành tích của ngựa.
     *
     * @param request Chứa mã horseId và các tham số phân trang (page, size)
     * @return DTO chứa thống kê (số lần 1,2,3, tiền thưởng) và danh sách các trận đã tham gia
     */
    HorseHistoryResponseDto getHorseHistory(HorseHistoryRequestDto request);
}


package com.horseracing.backend.service;

import com.horseracing.backend.dto.app.RaceResponseDto;
import com.horseracing.backend.dto.app.RaceSaveRequestDto;
import com.horseracing.backend.dto.web.RaceListRequestDto;
import com.horseracing.backend.dto.web.RaceListResponseDto;

/**
 * Interface định nghĩa các dịch vụ (Service) quản lý Giải đua / Trận đua (Race).
 */
public interface RaceService {

    /**
     * Thêm mới hoặc cập nhật thông tin trận đua (Upsert).
     *
     * @param dto Dữ liệu trận đua cần lưu
     * @return DTO thông tin trận đua đã lưu cho App
     */
    RaceResponseDto save(RaceSaveRequestDto dto);

    /**
     * Tìm kiếm và lọc danh sách các trận đua theo điều kiện (tên, cấp độ, khu vực, hướng đua...).
     *
     * @param request Tiêu chí lọc và thông tin phân trang
     * @return Danh sách các trận đua phù hợp
     */
    RaceListResponseDto listRaces(RaceListRequestDto request);
}


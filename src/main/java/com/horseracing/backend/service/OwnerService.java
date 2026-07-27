package com.horseracing.backend.service;

import com.horseracing.backend.dto.app.OwnerResponseDto;
import com.horseracing.backend.dto.app.OwnerSaveRequestDto;
import com.horseracing.backend.dto.web.OwnerHistoryRequestDto;
import com.horseracing.backend.dto.web.OwnerHistoryResponseDto;
import com.horseracing.backend.dto.web.OwnerRaceResultRequestDto;
import com.horseracing.backend.dto.web.OwnerRaceResultResponseDto;

/**
 * Interface định nghĩa các dịch vụ (Service) quản lý Chủ sở hữu ngựa (Owner).
 */
public interface OwnerService {

    /**
     * Thêm mới hoặc cập nhật chủ sở hữu (Upsert).
     *
     * @param dto Dữ liệu chủ sở hữu cần lưu
     * @return DTO kết quả lưu cho App
     */
    OwnerResponseDto save(OwnerSaveRequestDto dto);

    /**
     * Tìm kiếm thông tin chủ sở hữu theo mã ownerId.
     *
     * @param ownerId Mã chủ sở hữu
     * @return DTO thông tin chủ sở hữu cho Web
     */
    com.horseracing.backend.dto.web.OwnerResponseDto findByOwnerId(String ownerId);

    /**
     * Lấy kết quả các trận đua của các con ngựa thuộc chủ sở hữu này.
     *
     * @param request Chứa ownerId và tham số phân trang
     * @return Kết quả danh sách trận đua
     */
    OwnerRaceResultResponseDto getOwnerRaceResult(OwnerRaceResultRequestDto request);

    /**
     * Lấy lịch sử và thống kê thành tích tổng quan của các con ngựa thuộc sở hữu.
     *
     * @param request Chứa ownerId và tham số phân trang
     * @return Thống kê thành tích và danh sách lịch sử
     */
    OwnerHistoryResponseDto getOwnerHistory(OwnerHistoryRequestDto request);
}


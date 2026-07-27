package com.horseracing.backend.service;

import com.horseracing.backend.dto.app.RaceDetailResponseDto;
import com.horseracing.backend.dto.app.RaceDetailSaveRequestDto;
import com.horseracing.backend.dto.web.RaceDetailListRequestDto;
import com.horseracing.backend.dto.web.RaceDetailListResponseDto;

/**
 * Interface định nghĩa các dịch vụ (Service) quản lý Chi tiết trận đua (RaceDetail).
 */
public interface RaceDetailService {

    /**
     * Lưu thông tin chi tiết của ngựa trong một trận đua (Upsert theo cặp raceId và horseId).
     *
     * @param dto Thông tin chi tiết trận đua cần lưu
     * @return Kết quả lưu chi tiết trận đua
     */
    RaceDetailResponseDto save(RaceDetailSaveRequestDto dto);

    /**
     * Danh sách tất cả chi tiết thi đấu (kết quả các con ngựa) trong một trận đua chỉ định.
     *
     * @param request Chứa raceId và tham số phân trang
     * @return Danh sách chi tiết trận đua kèm tên Ngựa, Kỵ sĩ, Huấn luyện viên
     */
    RaceDetailListResponseDto listRaceDetails(RaceDetailListRequestDto request);
}


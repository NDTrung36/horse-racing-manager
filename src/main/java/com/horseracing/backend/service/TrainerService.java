package com.horseracing.backend.service;

import com.horseracing.backend.dto.app.TrainerResponseDto;
import com.horseracing.backend.dto.app.TrainerSaveRequestDto;
import com.horseracing.backend.dto.web.TrainerHistoryRequestDto;
import com.horseracing.backend.dto.web.TrainerHistoryResponseDto;
import com.horseracing.backend.dto.web.TrainerRaceResultRequestDto;
import com.horseracing.backend.dto.web.TrainerRaceResultResponseDto;

/**
 * Interface định nghĩa các dịch vụ (Service) quản lý Huấn luyện viên (Trainer).
 */
public interface TrainerService {

    /**
     * Thêm mới hoặc cập nhật huấn luyện viên (Upsert).
     *
     * @param dto Dữ liệu huấn luyện viên cần lưu
     * @return DTO kết quả lưu cho App
     */
    TrainerResponseDto save(TrainerSaveRequestDto dto);

    /**
     * Tìm kiếm thông tin huấn luyện viên theo mã trainerId.
     *
     * @param trainerId Mã huấn luyện viên
     * @return DTO huấn luyện viên cho Web
     */
    com.horseracing.backend.dto.web.TrainerResponseDto findByTrainerId(String trainerId);

    /**
     * Lấy danh sách kết quả các trận đua có sự tham gia huấn luyện của Huấn luyện viên này.
     *
     * @param request Chứa trainerId và tham số phân trang
     * @return Kết quả các trận đua
     */
    TrainerRaceResultResponseDto getTrainerRaceResult(TrainerRaceResultRequestDto request);

    /**
     * Lấy lịch sử thi đấu và thống kê tỷ lệ thắng của Huấn luyện viên.
     *
     * @param request Chứa trainerId và tham số phân trang
     * @return Kết quả thống kê thành tích và danh sách lịch sử thi đấu
     */
    TrainerHistoryResponseDto getTrainerHistory(TrainerHistoryRequestDto request);
}


package com.horseracing.backend.service;

import com.horseracing.backend.dto.app.BreederResponseDto;
import com.horseracing.backend.dto.app.BreederSaveRequestDto;

/**
 * Interface định nghĩa các dịch vụ (Service) quản lý thông tin Nhà phối giống (Breeder).
 */
public interface BreederService {

    /**
     * Thêm mới hoặc cập nhật thông tin nhà phối giống (Upsert).
     *
     * @param dto Dữ liệu nhà phối giống cần lưu từ Request
     * @return Thông tin nhà phối giống đã lưu dưới dạng DTO cho App
     */
    BreederResponseDto save(BreederSaveRequestDto dto);

    /**
     * Tìm kiếm thông tin nhà phối giống theo mã breederId.
     *
     * @param breederId Mã định danh nhà phối giống
     * @return Thông tin nhà phối giống tìm được
     */
    BreederResponseDto findByBreederId(String breederId);
}


package com.horseracing.backend.exception;

/**
 * Ngoại lệ tùy chỉnh (Custom Exception) bắn ra khi một tài nguyên phụ thuộc không tồn tại.
 * Ví dụ: Khi lưu RaceDetail mà HorseId hoặc RaceId chưa có trong hệ thống.
 */
public class DependencyNotFoundException extends RuntimeException {

    /**
     * Khởi tạo ngoại lệ với thông điệp lỗi cụ thể.
     *
     * @param message Thông điệp mô tả chi tiết lỗi phụ thuộc không tìm thấy
     */
    public DependencyNotFoundException(String message) {
        super(message);
    }
}


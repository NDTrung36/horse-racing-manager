package com.horseracing.backend.exception;

/**
 * Ngoại lệ tùy chỉnh (Custom Exception) bắn ra khi tài nguyên bị trùng lặp.
 * Ví dụ: Khi cố gắng thêm mới một đối tượng đã tồn tại mã ID trong cơ sở dữ liệu.
 */
public class DuplicateResourceException extends RuntimeException {

    /**
     * Khởi tạo ngoại lệ trùng lặp tài nguyên với thông điệp lỗi.
     *
     * @param message Thông điệp mô tả chi tiết lỗi trùng lặp
     */
    public DuplicateResourceException(String message) {
        super(message);
    }
}


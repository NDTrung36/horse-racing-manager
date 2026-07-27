package com.horseracing.backend.exception;

/**
 * Ngoại lệ tùy chỉnh (Custom Exception) bắn ra khi không tìm thấy tài nguyên trong hệ thống.
 * Ví dụ: Khi tìm kiếm Ngựa, Kỵ sĩ hay Giải đua theo ID mà đối tượng đó không có trong DB.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Khởi tạo ngoại lệ không tìm thấy tài nguyên với thông điệp mô tả lỗi.
     *
     * @param message Thông điệp mô tả chi tiết lỗi không tìm thấy
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}


package com.horseracing.backend.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Cấu trúc đối tượng phản hồi lỗi chuẩn hóa (Standardized Error Response DTO).
 * Được gửi về cho phía Client (Frontend/Web/Mobile) mỗi khi có ngoại lệ xảy ra.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {

    /** Mã trạng thái HTTP (Ví dụ: 400 - Bad Request, 404 - Not Found, 500 - Internal Error) */
    private int status;

    /** Thông điệp giải thích chi tiết về lỗi xảy ra */
    private String message;

    /** Thời điểm xảy ra lỗi */
    private LocalDateTime timestamp;
}


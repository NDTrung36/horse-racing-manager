package com.horseracing.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Lớp bắt và xử lý ngoại lệ tập trung trên toàn hệ thống (Global Exception Handler).
 * Annotation @RestControllerAdvice giúp lắng nghe tất cả các Exception bắn ra từ tầng Controller.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Xử lý ngoại lệ Validation dữ liệu đầu vào (Ví dụ: Các trường đánh dấu @NotNull, @NotBlank bị trống).
     *
     * @param ex Ngoại lệ MethodArgumentNotValidException do Spring Validation bắn ra
     * @return Response 400 Bad Request kèm danh sách các trường vi phạm validation
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        // Lấy danh sách các trường lỗi và nối thành 1 chuỗi thông báo chi tiết
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        // Tạo đối tượng phản hồi lỗi chuẩn hóa
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .message("Validation failed: " + details)
                .timestamp(LocalDateTime.now())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý ngoại lệ không tìm thấy tài nguyên (Ví dụ: Không tìm thấy Ngựa, Kỵ sĩ theo ID).
     *
     * @param ex Ngoại lệ ResourceNotFoundException tự định nghĩa
     * @return Response 404 Not Found
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Xử lý ngoại lệ thiếu dữ liệu phụ thuộc (Ví dụ: Tạo RaceDetail nhưng HorseId hoặc RaceId chưa có trong hệ thống).
     *
     * @param ex Ngoại lệ DependencyNotFoundException tự định nghĩa
     * @return Response 400 Bad Request
     */
    @ExceptionHandler(DependencyNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleDependencyNotFoundException(DependencyNotFoundException ex) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý tất cả các ngoại lệ không xác định khác (Uncaught System Exceptions / Internal Error).
     *
     * @param ex Lớp cha Exception của tất cả các lỗi trong Java
     * @return Response 500 Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message(ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred")
                .timestamp(LocalDateTime.now())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}


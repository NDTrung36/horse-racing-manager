package com.horseracing.backend.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.horseracing.backend.exception.ErrorResponse;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Filter kiểm tra API Key cho App API.
 *
 * Quy tắc:
 *  - Path bắt đầu bằng /api/ → Web API → bỏ qua, cho đi tiếp.
 *  - Path còn lại → App API → bắt buộc có header X-API-KEY khớp giá trị cấu hình.
 *  - Actuator (/actuator/**) và static resource cũng được bỏ qua.
 */
@Component
public class ApiKeyFilter implements Filter {

    private static final String API_KEY_HEADER = "X-API-KEY";

    @Value("${app.api.key}")
    private String configuredApiKey;

    private final ObjectMapper objectMapper;

    public ApiKeyFilter() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String path = httpRequest.getRequestURI();

        // Web API (/api/**), actuator, và static resource → bỏ qua kiểm tra
        if (path.startsWith("/api/") || path.startsWith("/actuator/") || path.startsWith("/static/")) {
            chain.doFilter(request, response);
            return;
        }

        // App API → kiểm tra API key
        String providedKey = httpRequest.getHeader(API_KEY_HEADER);
        if (configuredApiKey.equals(providedKey)) {
            chain.doFilter(request, response);
            return;
        }

        // Sai/thiếu key → trả 401 với JSON chuẩn ErrorResponse
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.UNAUTHORIZED.value())
                .message("Unauthorized: API key không hợp lệ hoặc bị thiếu")
                .timestamp(LocalDateTime.now())
                .build();

        httpResponse.setStatus(HttpStatus.UNAUTHORIZED.value());
        httpResponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
        httpResponse.setCharacterEncoding("UTF-8");
        httpResponse.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }
}

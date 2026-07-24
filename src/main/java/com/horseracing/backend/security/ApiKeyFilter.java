package com.horseracing.backend.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.horseracing.backend.exception.ErrorResponse;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class ApiKeyFilter implements Filter {

    private static final String API_KEY_HEADER = "X-API-KEY";

    @Value("${app.api.key}")
    private String configuredApiKey;

    private final ObjectMapper objectMapper;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String path = httpRequest.getRequestURI();

        if (path.startsWith("/api/") || path.startsWith("/actuator/") || path.startsWith("/static/")) {
            chain.doFilter(request, response);
            return;
        }

        String providedKey = httpRequest.getHeader(API_KEY_HEADER);
        if (configuredApiKey.equals(providedKey)) {
            chain.doFilter(request, response);
            return;
        }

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

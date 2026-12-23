package com.finausentry.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finausentry.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * ============================================================================
 * FINAUSENTRY AML PLATFORM - AUTHENTICATION ENTRY POINT
 * ============================================================================
 * Handles unauthenticated HTTP 401 Unauthorized exceptions by serializing a
 * standardized ApiResponse JSON payload.
 * ============================================================================
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        ApiResponse<Void> apiResponse = ApiResponse.error("Authentication required: " + authException.getMessage());
        objectMapper.findAndRegisterModules().writeValue(response.getOutputStream(), apiResponse);
    }
}

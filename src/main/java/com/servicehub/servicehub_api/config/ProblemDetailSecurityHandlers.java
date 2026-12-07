package com.servicehub.servicehub_api.config;

import com.servicehub.servicehub_api.exception.ProblemSupport;
import com.servicehub.servicehub_api.exception.ProblemTypes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Component
public class ProblemDetailSecurityHandlers implements AuthenticationEntryPoint, AccessDeniedHandler {
    private final ObjectMapper objectMapper;
    public ProblemDetailSecurityHandlers(ObjectMapper objectMapper) { this.objectMapper = objectMapper; }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException {
        write(response, request, HttpStatus.UNAUTHORIZED, ProblemTypes.UNAUTHORIZED, "Autenticação necessária: envie um token Bearer válido.");
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException {
        write(response, request, HttpStatus.FORBIDDEN, ProblemTypes.FORBIDDEN, "Você não tem permissão para executar esta operação.");
    }

    private void write(HttpServletResponse response, HttpServletRequest request, HttpStatus status, String type, String detail) throws IOException {
        ProblemDetail problem = ProblemSupport.build(status, type, detail, request);
        response.setStatus(status.value());
        response.setContentType("application/problem+json");
        objectMapper.writeValue(response.getWriter(), problem);
    }
}

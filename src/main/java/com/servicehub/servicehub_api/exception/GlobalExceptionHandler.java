package com.servicehub.servicehub_api.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException exception, HttpServletRequest request) {
        return ProblemSupport.build(HttpStatus.NOT_FOUND, ProblemTypes.NOT_FOUND, exception.getMessage(), request);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ProblemDetail handleDuplicate(DuplicateResourceException exception, HttpServletRequest request) {
        return ProblemSupport.build(HttpStatus.CONFLICT, ProblemTypes.EMAIL_ALREADY_EXISTS, exception.getMessage(), request);
    }

    @ExceptionHandler(BusinessConflictException.class)
    public ProblemDetail handleBusinessConflict(BusinessConflictException exception, HttpServletRequest request) {
        return ProblemSupport.build(HttpStatus.CONFLICT, ProblemTypes.BUSINESS_RULE, exception.getMessage(), request);
    }

    @ExceptionHandler(InvalidTransitionException.class)
    public ProblemDetail handleInvalidTransition(InvalidTransitionException exception, HttpServletRequest request) {
        return ProblemSupport.build(HttpStatus.CONFLICT, ProblemTypes.INVALID_TRANSITION, exception.getMessage(), request);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ProblemDetail handleUnauthorized(UnauthorizedException exception, HttpServletRequest request) {
        return ProblemSupport.build(HttpStatus.UNAUTHORIZED, ProblemTypes.UNAUTHORIZED, exception.getMessage(), request);
    }

    @ExceptionHandler(ForbiddenException.class)
    public ProblemDetail handleForbidden(ForbiddenException exception, HttpServletRequest request) {
        return ProblemSupport.build(HttpStatus.FORBIDDEN, ProblemTypes.FORBIDDEN, exception.getMessage(), request);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ProblemDetail handleBusinessRule(BusinessRuleException exception, HttpServletRequest request) {
        return ProblemSupport.build(HttpStatus.BAD_REQUEST, ProblemTypes.VALIDATION_ERROR, exception.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException exception, HttpServletRequest request) {
        List<Map<String, String>> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of("field", error.getField(), "message", String.valueOf(error.getDefaultMessage())))
                .toList();
        ProblemDetail problem = ProblemSupport.build(HttpStatus.BAD_REQUEST, ProblemTypes.VALIDATION_ERROR,
                "Um ou mais campos estão inválidos.", request);
        problem.setProperty("errors", errors);
        return problem;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException exception, HttpServletRequest request) {
        Class<?> requiredType = exception.getRequiredType();
        String detail = requiredType != null && requiredType.isEnum()
                ? "Valor inválido para '" + exception.getName() + "'. Valores aceitos: " + Arrays.toString(requiredType.getEnumConstants())
                : "Valor inválido para o parâmetro '" + exception.getName() + "'.";
        return ProblemSupport.build(HttpStatus.BAD_REQUEST, ProblemTypes.VALIDATION_ERROR, detail, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleMalformedJson(HttpServletRequest request) {
        return ProblemSupport.build(HttpStatus.BAD_REQUEST, ProblemTypes.VALIDATION_ERROR, "JSON malformado.", request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(HttpServletRequest request) {
        return ProblemSupport.build(HttpStatus.FORBIDDEN, ProblemTypes.FORBIDDEN, "Você não tem permissão para executar esta ação.", request);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception exception, HttpServletRequest request) {
        log.error("Erro inesperado processando {} {}", request.getMethod(), request.getRequestURI(), exception);
        return ProblemSupport.build(HttpStatus.INTERNAL_SERVER_ERROR, ProblemTypes.INTERNAL_ERROR,
                "Erro inesperado. Consulte o suporte informando o X-Request-Id desta resposta.", request);
    }
}

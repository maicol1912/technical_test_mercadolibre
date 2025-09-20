package com.mercadolibre.distributed_inventory.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mercadolibre.distributed_inventory.domain.exception.AccessDeniedException;
import com.mercadolibre.distributed_inventory.domain.exception.DomainException;
import com.mercadolibre.distributed_inventory.domain.exception.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Data
    public static class ErrorResponse {
        private String timestamp;
        private int status;
        private String error;
        private String message;
        private String path;
        private String traceId;
        private Map<String, Object> details;

        public ErrorResponse() {}

        public ErrorResponse(HttpStatus status, String message, String path) {
            this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            this.status = status.value();
            this.error = status.getReasonPhrase();
            this.message = message;
            this.path = path;
            this.details = new HashMap<>();
        }
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponse> handleDomainException(
            DomainException ex, HttpServletRequest request) {

        log.warn("Domain exception on path: {} - {}", request.getRequestURI(), ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                ex.getHttpStatus(),
                ex.getMessage(),
                request.getRequestURI()
        );

        errorResponse.getDetails().put("errorCode", ex.getErrorCode());

        return ResponseEntity.status(ex.getHttpStatus()).body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {

        ExceptionInfo exceptionInfo = getExceptionInfo(ex);

        if (exceptionInfo.getStatus().is5xxServerError()) {
            log.error("Server error on path: {} - {}", request.getRequestURI(), ex.getMessage(), ex);
        } else {
            log.warn("Client error on path: {} - {}", request.getRequestURI(), ex.getMessage());
        }

        ErrorResponse errorResponse = new ErrorResponse(
                exceptionInfo.getStatus(),
                exceptionInfo.getMessage(),
                request.getRequestURI()
        );

        addSpecificDetails(ex, errorResponse, request);

        return ResponseEntity.status(exceptionInfo.getStatus()).body(errorResponse);
    }

    private ExceptionInfo getExceptionInfo(Exception ex) {
        if (ex instanceof MethodArgumentNotValidException) {
            return new ExceptionInfo(HttpStatus.BAD_REQUEST, "Validation failed");
        }
        if (ex instanceof BindException) {
            return new ExceptionInfo(HttpStatus.BAD_REQUEST, "Invalid request parameters");
        }
        if (ex instanceof ConstraintViolationException) {
            return new ExceptionInfo(HttpStatus.BAD_REQUEST, "Constraint validation failed");
        }

        if (ex instanceof HttpMessageNotReadableException) {
            return new ExceptionInfo(HttpStatus.BAD_REQUEST, "Malformed JSON request");
        }
        if (ex instanceof MethodArgumentTypeMismatchException) {
            MethodArgumentTypeMismatchException typeMismatch = (MethodArgumentTypeMismatchException) ex;
            return new ExceptionInfo(HttpStatus.BAD_REQUEST,
                    String.format("Invalid value for parameter '%s'", typeMismatch.getName()));
        }
        if (ex instanceof MissingServletRequestParameterException) {
            MissingServletRequestParameterException missingParam = (MissingServletRequestParameterException) ex;
            return new ExceptionInfo(HttpStatus.BAD_REQUEST,
                    String.format("Required parameter '%s' is missing", missingParam.getParameterName()));
        }

        if (ex instanceof NoHandlerFoundException) {
            return new ExceptionInfo(HttpStatus.NOT_FOUND, "Resource not found");
        }
        if (ex instanceof HttpRequestMethodNotSupportedException) {
            HttpRequestMethodNotSupportedException methodNotSupported = (HttpRequestMethodNotSupportedException) ex;
            return new ExceptionInfo(HttpStatus.METHOD_NOT_ALLOWED,
                    String.format("Method '%s' not supported", methodNotSupported.getMethod()));
        }
        if (ex instanceof HttpMediaTypeNotSupportedException) {
            return new ExceptionInfo(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Media type not supported");
        }

        if (ex instanceof AccessDeniedException || ex instanceof org.springframework.security.access.AccessDeniedException) {
            return new ExceptionInfo(HttpStatus.FORBIDDEN, "Access denied: You do not have permission to perform this action");
        }

        if (ex instanceof DataIntegrityViolationException) {
            return new ExceptionInfo(HttpStatus.CONFLICT, "Data integrity constraint violation");
        }
        if (ex instanceof DataAccessException) {
            return new ExceptionInfo(HttpStatus.INTERNAL_SERVER_ERROR, "Database access error");
        }

        if (ex instanceof NotFoundException) {
            return new ExceptionInfo(HttpStatus.NOT_FOUND, "Resource not found");
        }
        if (ex instanceof IllegalArgumentException) {
            return new ExceptionInfo(HttpStatus.BAD_REQUEST,
                    ex.getMessage() != null ? ex.getMessage() : "Invalid argument");
        }

        return new ExceptionInfo(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    }

    private void addSpecificDetails(Exception ex, ErrorResponse errorResponse, HttpServletRequest request) {
        errorResponse.getDetails().put("exceptionType", ex.getClass().getSimpleName());

        if (ex instanceof MethodArgumentNotValidException) {
            MethodArgumentNotValidException validationEx = (MethodArgumentNotValidException) ex;
            List<String> validationErrors = validationEx.getBindingResult()
                    .getFieldErrors()
                    .stream()
                    .map(this::formatFieldError)
                    .collect(Collectors.toList());
            errorResponse.getDetails().put("validationErrors", validationErrors);
        }

        if (ex instanceof BindException) {
            BindException bindEx = (BindException) ex;
            List<String> bindingErrors = bindEx.getBindingResult()
                    .getFieldErrors()
                    .stream()
                    .map(this::formatFieldError)
                    .collect(Collectors.toList());
            errorResponse.getDetails().put("bindingErrors", bindingErrors);
        }

        if (ex instanceof ConstraintViolationException) {
            ConstraintViolationException constraintEx = (ConstraintViolationException) ex;
            List<String> violations = constraintEx.getConstraintViolations()
                    .stream()
                    .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                    .collect(Collectors.toList());
            errorResponse.getDetails().put("violations", violations);
        }

        if (ex instanceof MethodArgumentTypeMismatchException) {
            MethodArgumentTypeMismatchException typeMismatch = (MethodArgumentTypeMismatchException) ex;
            errorResponse.getDetails().put("parameter", typeMismatch.getName());
            errorResponse.getDetails().put("expectedType", typeMismatch.getRequiredType() != null ?
                    typeMismatch.getRequiredType().getSimpleName() : "unknown");
        }

        if (ex instanceof MissingServletRequestParameterException) {
            MissingServletRequestParameterException missingParam = (MissingServletRequestParameterException) ex;
            errorResponse.getDetails().put("missingParameter", missingParam.getParameterName());
        }

        if (ex instanceof HttpRequestMethodNotSupportedException) {
            HttpRequestMethodNotSupportedException methodNotSupported = (HttpRequestMethodNotSupportedException) ex;
            errorResponse.getDetails().put("supportedMethods", methodNotSupported.getSupportedHttpMethods());
        }

        if (ex instanceof HttpMediaTypeNotSupportedException) {
            HttpMediaTypeNotSupportedException mediaTypeNotSupported = (HttpMediaTypeNotSupportedException) ex;
            errorResponse.getDetails().put("supportedMediaTypes", mediaTypeNotSupported.getSupportedMediaTypes());
        }
    }

    private String formatFieldError(FieldError fieldError) {
        return String.format("%s: %s (rejected value: %s)",
                fieldError.getField(),
                fieldError.getDefaultMessage(),
                fieldError.getRejectedValue());
    }

    private static class ExceptionInfo {
        private final HttpStatus status;
        private final String message;

        public ExceptionInfo(HttpStatus status, String message) {
            this.status = status;
            this.message = message;
        }

        public HttpStatus getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }
    }
}
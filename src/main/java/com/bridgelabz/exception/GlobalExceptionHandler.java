package com.bridgelabz.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * UC17 – Centralized REST exception handler.
 * Intercepts exceptions from all controllers and returns structured JSON errors.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ----------------------------------------------------------------
    // Bean Validation failures (@Valid)
    // ----------------------------------------------------------------
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(
            MethodArgumentNotValidException ex, WebRequest request) {

        String firstMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .findFirst()
                .orElse("Validation failed");

        String path = ex.getBindingResult().getObjectName();

        logger.warn("Validation error on {}: {}", path, firstMessage);
        return buildResponse(HttpStatus.BAD_REQUEST,
                "Quantity Measurement Error", firstMessage, path);
    }

    // ----------------------------------------------------------------
    // Domain exceptions
    // ----------------------------------------------------------------
    @ExceptionHandler(QuantityMeasurementException.class)
    public ResponseEntity<Map<String, Object>> handleQuantityException(
            QuantityMeasurementException ex, WebRequest request) {

        String path = request.getDescription(false).replace("uri=", "");
        logger.warn("QuantityMeasurementException at {}: {}", path, ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST,
                "Quantity Measurement Error", ex.getMessage(), path);
    }

    // ----------------------------------------------------------------
    // Catch-all
    // ----------------------------------------------------------------
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGlobalException(
            Exception ex, WebRequest request) {

        String path = request.getDescription(false).replace("uri=", "");
        logger.error("Unhandled exception at {}: {}", path, ex.getMessage(), ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error", ex.getMessage(), path);
    }

    // ----------------------------------------------------------------
    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status, String error, String message, String path) {

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);
        body.put("path", path);
        return ResponseEntity.status(status).body(body);
    }
}

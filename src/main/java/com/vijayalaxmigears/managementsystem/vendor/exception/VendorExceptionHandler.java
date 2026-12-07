package com.vijayalaxmigears.managementsystem.vendor.exception;

import jakarta.validation.ConstraintViolationException;

import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice(
        assignableTypes = com.vijayalaxmigears.managementsystem.vendor.VendorController.class
)
@Slf4j
public class VendorExceptionHandler {

    // --------------------------------------------------
    // VENDOR NOT FOUND - 404
    // --------------------------------------------------

    @ExceptionHandler(VendorNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleVendorNotFound(
            VendorNotFoundException exception) {

        log.warn("Vendor not found: {}", exception.getMessage());

        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                null
        );
    }

    // --------------------------------------------------
    // VALIDATION ERRORS - 400
    // --------------------------------------------------

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException exception) {

        Map<String, String> validationErrors = new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        validationErrors.put(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        log.warn("Vendor request validation failed");

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                validationErrors
        );
    }

    // --------------------------------------------------
    // CONSTRAINT VIOLATION - 400
    // --------------------------------------------------

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(
            ConstraintViolationException exception) {

        Map<String, String> validationErrors = exception
                .getConstraintViolations()
                .stream()
                .collect(Collectors.toMap(
                        violation ->
                                violation.getPropertyPath().toString(),
                        violation ->
                                violation.getMessage(),
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));

        log.warn("Vendor constraint validation failed");

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Constraint validation failed",
                validationErrors
        );
    }

    // --------------------------------------------------
    // UNEXPECTED EXCEPTIONS - 500
    // --------------------------------------------------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpectedException(
            Exception exception) {

        log.error(
                "Unexpected error occurred in Vendor module",
                exception
        );

        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred while processing the vendor request",
                null
        );
    }

    // --------------------------------------------------
    // COMMON ERROR RESPONSE BUILDER
    // --------------------------------------------------

    private ResponseEntity<Map<String, Object>> buildErrorResponse(
            HttpStatus status,
            String message,
            Object validationDetails) {

        Map<String, Object> errorResponse = new LinkedHashMap<>();

        errorResponse.put("timestamp", LocalDateTime.now());
        errorResponse.put("status", status.value());
        errorResponse.put("error", status.getReasonPhrase());
        errorResponse.put("message", message);

        if (validationDetails != null) {
            errorResponse.put("validationErrors", validationDetails);
        }

        return ResponseEntity.status(status).body(errorResponse);
    }
}
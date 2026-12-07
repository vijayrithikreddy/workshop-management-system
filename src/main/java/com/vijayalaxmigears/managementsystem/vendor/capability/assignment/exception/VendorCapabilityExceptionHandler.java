package com.vijayalaxmigears.managementsystem.vendor.capability.assignment.exception;

import com.vijayalaxmigears.managementsystem.vendor.exception.VendorNotFoundException;
import com.vijayalaxmigears.managementsystem.vendor.capability.exception.CapabilityNotFoundException;

import jakarta.validation.ConstraintViolationException;

import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice(
    assignableTypes = com.vijayalaxmigears.managementsystem.vendor.capability.assignment.VendorCapabilityController.class
)
@Slf4j
public class VendorCapabilityExceptionHandler {

    // --------------------------------------------------
    // VENDOR NOT FOUND
    // --------------------------------------------------

    @ExceptionHandler(VendorNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleVendorNotFound(
            VendorNotFoundException exception) {

        log.warn("Vendor not found: {}", exception.getMessage());

        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                null
        );
    }

    // --------------------------------------------------
    // CAPABILITY NOT FOUND
    // --------------------------------------------------

    @ExceptionHandler(CapabilityNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleCapabilityNotFound(
            CapabilityNotFoundException exception) {

        log.warn("Capability not found: {}", exception.getMessage());

        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                null
        );
    }

    // --------------------------------------------------
    // DUPLICATE ASSIGNMENT
    // --------------------------------------------------

    @ExceptionHandler(VendorCapabilityAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateAssignment(
            VendorCapabilityAlreadyExistsException exception) {

        log.warn("Duplicate vendor capability assignment");

        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                null
        );
    }

    // --------------------------------------------------
    // ASSIGNMENT NOT FOUND
    // --------------------------------------------------

    @ExceptionHandler(VendorCapabilityNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleAssignmentNotFound(
            VendorCapabilityNotFoundException exception) {

        log.warn("Vendor capability assignment not found");

        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                null
        );
    }

    // --------------------------------------------------
    // INACTIVE VENDOR OR CAPABILITY
    // --------------------------------------------------

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidAssignmentState(
            IllegalStateException exception) {

        log.warn("Vendor capability assignment rejected: {}", exception.getMessage());

        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                null
        );
    }

    // --------------------------------------------------
    // DATABASE CONSTRAINT VIOLATION
    // --------------------------------------------------

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrityViolation(
            DataIntegrityViolationException exception) {

        log.warn("Vendor capability database constraint violation");

        return buildResponse(
                HttpStatus.CONFLICT,
                "The requested vendor capability assignment conflicts with existing data",
                null
        );
    }

    // --------------------------------------------------
    // VALIDATION ERRORS
    // --------------------------------------------------

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException exception) {

        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                errors
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(
            ConstraintViolationException exception) {

        Map<String, String> errors = exception.getConstraintViolations()
                .stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        violation -> violation.getMessage(),
                        (first, second) -> first,
                        LinkedHashMap::new
                ));

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Constraint validation failed",
                errors
        );
    }

    // --------------------------------------------------
    // UNEXPECTED EXCEPTIONS
    // --------------------------------------------------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpected(
            Exception exception) {

        log.error(
                "Unexpected error in VendorCapability module",
                exception
        );

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred while processing the vendor capability request",
                null
        );
    }

    // --------------------------------------------------
    // COMMON RESPONSE BUILDER
    // --------------------------------------------------

    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status,
            String message,
            Object validationErrors) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("timestamp", LocalDateTime.now());
        response.put("status", status.value());
        response.put("error", status.getReasonPhrase());
        response.put("message", message);

        if (validationErrors != null) {
            response.put("validationErrors", validationErrors);
        }

        return ResponseEntity.status(status).body(response);
    }
}
package com.vijayalaxmigears.managementsystem.item.itemspecification.exception;

import com.vijayalaxmigears.managementsystem.item.exception.ItemNotFoundException;
import com.vijayalaxmigears.managementsystem.item.itemspecification.ItemSpecificationController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice(assignableTypes = ItemSpecificationController.class)
public class ItemSpecificationExceptionHandler {

    private Map<String, Object> buildErrorResponse(
            HttpStatus status,
            String message,
            String path
    ) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("timestamp", LocalDateTime.now());
        response.put("status", status.value());
        response.put("error", status.getReasonPhrase());
        response.put("message", message);
        response.put("path", path);

        return response;
    }

    // -------------------- Specification Not Found --------------------

    @ExceptionHandler(ItemSpecificationNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleSpecificationNotFound(
            ItemSpecificationNotFoundException ex,
            HttpServletRequest request
    ) {

        log.warn("Specification not found: {}", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(buildErrorResponse(
                        HttpStatus.NOT_FOUND,
                        ex.getMessage(),
                        request.getRequestURI()
                ));
    }

    // -------------------- Item Not Found --------------------

    @ExceptionHandler(ItemNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleItemNotFound(
            ItemNotFoundException ex,
            HttpServletRequest request
    ) {

        log.warn("Item not found: {}", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(buildErrorResponse(
                        HttpStatus.NOT_FOUND,
                        ex.getMessage(),
                        request.getRequestURI()
                ));
    }

    // -------------------- Invalid Operation --------------------

    @ExceptionHandler(InvalidItemSpecificationOperationException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidOperation(
            InvalidItemSpecificationOperationException ex,
            HttpServletRequest request
    ) {

        log.warn(
                "Invalid Item Specification operation: {}",
                ex.getMessage()
        );

        return ResponseEntity.badRequest()
                .body(buildErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        ex.getMessage(),
                        request.getRequestURI()
                ));
    }

    // -------------------- DTO Validation Errors --------------------

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {

        String errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error ->
                        error.getField() + ": "
                                + error.getDefaultMessage()
                )
                .collect(Collectors.joining(", "));

        return ResponseEntity.badRequest()
                .body(buildErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        errors,
                        request.getRequestURI()
                ));
    }

    // -------------------- Constraint Validation Errors --------------------

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request
    ) {

        String errors = ex.getConstraintViolations()
                .stream()
                .map(violation ->
                        violation.getPropertyPath() + ": "
                                + violation.getMessage()
                )
                .collect(Collectors.joining(", "));

        return ResponseEntity.badRequest()
                .body(buildErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        errors,
                        request.getRequestURI()
                ));
    }

    // -------------------- Invalid Request Body --------------------

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidRequestBody(
            HttpMessageNotReadableException ex,
            HttpServletRequest request
    ) {

        return ResponseEntity.badRequest()
                .body(buildErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "Invalid request body or unsupported enum value",
                        request.getRequestURI()
                ));
    }

    // -------------------- Unexpected Exceptions --------------------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpectedException(
            Exception ex,
            HttpServletRequest request
    ) {

        log.error(
                "Unexpected error in Item Specification module",
                ex
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(buildErrorResponse(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "An unexpected error occurred while processing the request",
                        request.getRequestURI()
                ));
    }
}

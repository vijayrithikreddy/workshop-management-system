package com.vijayalaxmigears.managementsystem.item.itemattachment.exception;

import com.vijayalaxmigears.managementsystem.item.exception.ItemNotFoundException;
import com.vijayalaxmigears.managementsystem.item.itemattachment.ItemAttachmentController;
import com.vijayalaxmigears.managementsystem.item.itemattachment.exception.InvalidImageFileException;
import com.vijayalaxmigears.managementsystem.item.itemattachment.exception.InvalidItemAttachmentOperationException;
import com.vijayalaxmigears.managementsystem.item.itemattachment.exception.ItemAttachmentNotFoundException;
import com.vijayalaxmigears.managementsystem.item.itemattachment.exception.ItemAttachmentStorageException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice(assignableTypes = ItemAttachmentController.class)
@Slf4j
public class ItemAttachmentExceptionHandler {

    @ExceptionHandler({
            ItemAttachmentNotFoundException.class,
            ItemNotFoundException.class
    })
    public ResponseEntity<Map<String, Object>> handleNotFound(
            RuntimeException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler({
            InvalidItemAttachmentOperationException.class,
            InvalidImageFileException.class,
            MethodArgumentNotValidException.class,
            BindException.class,
            ConstraintViolationException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<Map<String, Object>> handleBadRequest(
            Exception exception,
            HttpServletRequest request
    ) {
        String message = exception.getMessage();

        if (exception instanceof MethodArgumentNotValidException ex) {
            message = ex.getBindingResult()
                    .getFieldErrors()
                    .stream()
                    .map(error -> error.getField() + ": "
                            + error.getDefaultMessage())
                    .findFirst()
                    .orElse("Invalid request data");

        } else if (exception instanceof BindException ex) {
            message = ex.getBindingResult()
                    .getFieldErrors()
                    .stream()
                    .map(error -> error.getField() + ": "
                            + error.getDefaultMessage())
                    .findFirst()
                    .orElse("Invalid request data");

        } else if (exception instanceof ConstraintViolationException ex) {
            message = ex.getConstraintViolations()
                    .stream()
                    .map(violation -> violation.getMessage())
                    .findFirst()
                    .orElse("Request validation failed");

        } else if (exception instanceof HttpMessageNotReadableException) {
            message = "Invalid request body or enum value";
        }

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                message,
                request
        );
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> handleFileTooLarge(
            MaxUploadSizeExceededException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.PAYLOAD_TOO_LARGE,
                "Uploaded file exceeds the maximum permitted size",
                request
        );
    }

    @ExceptionHandler(ItemAttachmentStorageException.class)
    public ResponseEntity<Map<String, Object>> handleStorageError(
            ItemAttachmentStorageException exception,
            HttpServletRequest request
    ) {
        log.error("Item attachment storage operation failed", exception);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Unable to complete the attachment storage operation",
                request
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpectedError(
            Exception exception,
            HttpServletRequest request
    ) {
        log.error("Unexpected Item Attachment API error", exception);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected server error occurred",
                request
        );
    }

    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request
    ) {
        Map<String, Object> body = new LinkedHashMap<>();

        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        body.put("path", request.getRequestURI());

        return ResponseEntity.status(status).body(body);
    }
}
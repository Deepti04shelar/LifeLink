
package com.lifelink.exception;

import jakarta.validation.ConstraintViolationException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Common error response
    private ResponseEntity<Map<String, String>> createErrorResponse(
            HttpStatus status, String message) {

        Map<String, String> error = Map.of(
                "message",
                message != null ? message : "Something went wrong!"
        );

        return ResponseEntity.status(status).body(error);
    }

    // Handle request body validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(
            MethodArgumentNotValidException exception) {

        Map<String, String> errors = new HashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errors);
    }

    // Handle parameter validation errors
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, String>> handleConstraintViolation(
            ConstraintViolationException exception) {

        return createErrorResponse(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
    }

    // Handle invalid JSON request body
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleInvalidRequestBody(
            HttpMessageNotReadableException exception) {

        return createErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid or missing request body!"
        );
    }

    // Handle missing request parameters
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, String>> handleMissingParameter(
            MissingServletRequestParameterException exception) {

        return createErrorResponse(
                HttpStatus.BAD_REQUEST,
                exception.getParameterName() + " is required!"
        );
    }

    // Handle database constraint errors
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDatabaseError(
            DataIntegrityViolationException exception) {

        return createErrorResponse(
                HttpStatus.CONFLICT,
                "Database constraint violation!"
        );
    }

    // Handle application runtime exceptions
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(
            RuntimeException exception) {

        String message = exception.getMessage();

        if (message == null) {
            message = "Something went wrong!";
        }

        // Authentication error
        if ("Invalid email or password!".equals(message)) {
            return createErrorResponse(
                    HttpStatus.UNAUTHORIZED, message);
        }

        // Resource not found
        if ("User not found!".equals(message) ||
                "Admin not found!".equals(message) ||
                "Donor profile not found!".equals(message) ||
                "Blood request not found!".equals(message)) {

            return createErrorResponse(
                    HttpStatus.NOT_FOUND, message);
        }

        // Access denied
        if ("You are not allowed to cancel this request!".equals(message) ||
                "This user is not an ADMIN!".equals(message)) {

            return createErrorResponse(
                    HttpStatus.FORBIDDEN, message);
        }

        // Conflict errors
        if ("Email already registered!".equals(message) ||
                message.contains("already responded") ||
                message.contains("already been accepted")) {

            return createErrorResponse(
                    HttpStatus.CONFLICT, message);
        }

        // Invalid input or request state
        if (message.equals("Invalid role!") ||
                message.equals("Invalid response status! Use ACCEPTED or REJECTED.") ||
                message.equals("Invalid request status!") ||
                message.contains("Only pending requests") ||
                message.contains("must contain at least 8 characters") ||
                message.contains("is required!")) {

            return createErrorResponse(
                    HttpStatus.BAD_REQUEST, message);
        }

        // Other business rule errors
        return createErrorResponse(
                HttpStatus.CONFLICT, message);
    }

    // Handle unexpected exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralException(
            Exception exception) {

        return createErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred!"
        );
    }
}

package com.lautaro.library.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Global exception handler for the application.
 *
 * <p>This class centralizes exception handling for controllers and services,
 * converting thrown exceptions into standardized HTTP responses.</p>
 *
 * <p>It ensures consistent error responses for validation errors,
 * domain-specific exceptions and unexpected server errors.</p>
 *
 * <p>Handled exceptions include:</p>
 * <ul>
 *     <li>Validation errors (MethodArgumentNotValidException)</li>
 *     <li>Custom application exceptions (BadRequestException, ResourseNotFoundException)</li>
 *     <li>Unexpected server errors (Exception)</li>
 * </ul>
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles validation errors triggered by @Valid annotations.
     *
     * <p>Collects all field validation messages and returns them
     * as a structured error response.</p>
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {

        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.toList());

        ErrorResponse response = new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Error de validacion", errors);

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ResourseNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEntityNotFound(ResourseNotFoundException ex) {

        ErrorResponse response = new ErrorResponse(HttpStatus.NOT_FOUND.value(), "Entidad no encontrada", List.of(ex.getMessage()));

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {

        ErrorResponse response = new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Internal Server Error", List.of("Ocurrió un error inesperado"));

        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(BadRequestException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Bad Request", List.of(ex.getMessage())));
    }

}
package com.poirs.operation.exception;

import com.poirs.common.dto.RestErrorResponse;
import feign.FeignException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<RestErrorResponse> handleNotFound(EntityNotFoundException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<RestErrorResponse> handleRemoteNotFound(FeignException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, "Remote service resource was not found", request);
    }

    @ExceptionHandler(FeignException.BadRequest.class)
    public ResponseEntity<RestErrorResponse> handleRemoteBadRequest(FeignException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Remote service rejected the request", request);
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<RestErrorResponse> handleRemoteError(FeignException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_GATEWAY, "Remote service call failed: " + ex.getMessage(), request);
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<RestErrorResponse> handleBadRequest(RuntimeException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RestErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return buildResponse(HttpStatus.BAD_REQUEST, "Validation failed: " + details, request);
    }

    private ResponseEntity<RestErrorResponse> buildResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request) {
        RestErrorResponse response = new RestErrorResponse(
                LocalDateTime.now(),
                status.value(),
                message,
                request.getRequestURI());
        return ResponseEntity.status(status).body(response);
    }
}

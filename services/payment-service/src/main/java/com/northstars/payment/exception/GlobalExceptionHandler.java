package com.northstars.payment.exception;

import com.northstars.payment.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.UUID;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(PaymentNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePaymentNotFound(PaymentNotFoundException ex) {
        String traceId = UUID.randomUUID().toString();
        logger.error("Payment not found - TraceId: {}, Message: {}", traceId, ex.getMessage());

        ErrorResponse error = new ErrorResponse(
                "Not Found",
                ex.getMessage(),
                "PAYMENT_NOT_FOUND",
                traceId
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(DuplicatePaymentException.class)
    public ResponseEntity<ErrorResponse> handleDuplicatePayment(DuplicatePaymentException ex) {
        String traceId = UUID.randomUUID().toString();
        logger.error("Duplicate payment - TraceId: {}, Message: {}", traceId, ex.getMessage());

        ErrorResponse error = new ErrorResponse(
                "Conflict",
                ex.getMessage(),
                "DUPLICATE_PAYMENT",
                traceId
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(InvalidPaymentStateException.class)
    public ResponseEntity<ErrorResponse> handleInvalidPaymentState(InvalidPaymentStateException ex) {
        String traceId = UUID.randomUUID().toString();
        logger.error("Invalid payment state - TraceId: {}, Message: {}", traceId, ex.getMessage());

        ErrorResponse error = new ErrorResponse(
                "Bad Request",
                ex.getMessage(),
                "INVALID_PAYMENT_STATE",
                traceId
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        String traceId = UUID.randomUUID().toString();

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));

        logger.error("Validation error - TraceId: {}, Message: {}", traceId, message);

        ErrorResponse error = new ErrorResponse(
                "Validation Error",
                message,
                "VALIDATION_ERROR",
                traceId
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        String traceId = UUID.randomUUID().toString();
        logger.error("Illegal argument - TraceId: {}, Message: {}", traceId, ex.getMessage());

        ErrorResponse error = new ErrorResponse(
                "Bad Request",
                ex.getMessage(),
                "INVALID_REQUEST",
                traceId
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        String traceId = UUID.randomUUID().toString();
        logger.error("Unexpected error - TraceId: {}, Message: {}", traceId, ex.getMessage(), ex);

        ErrorResponse error = new ErrorResponse(
                "Internal Server Error",
                "An unexpected error occurred. Please contact support with trace ID: " + traceId,
                "INTERNAL_ERROR",
                traceId
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}

package com.northstars.booking.exception;

import com.northstars.booking.dto.ErrorResponse;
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

/**
 * Global Exception Handler - Booking Service için merkezi hata yönetimi
 * 
 * Bu sınıf tüm controller'lardan fırlatılan exception'ları yakalar ve
 * tutarlı bir error response formatı döner
 * 
 * Avantajları:
 * - Tüm endpoint'lerde tutarlı error formatı
 * - HTTP status code'ları doğru mapping
 * - Detaylı error mesajları ve kodları
 */
@RestControllerAdvice  // Tüm controller'lar için geçerli
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Validation hatalarını yakalar (@Valid annotation'larından)
     * 
     * Örnek: Request body'de @NotBlank olan alan boş gelirse
     * Response: 400 Bad Request + validation error detayları
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        String traceId = UUID.randomUUID().toString();

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));

        logger.warn("Validation error - TraceId: {}, Message: {}", traceId, message);

        ErrorResponse error = new ErrorResponse(
                "Validation Error",
                message,
                "BOOKING_VALIDATION_ERROR",
                traceId
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * IllegalArgumentException'ları yakalar
     * 
     * Örnekler:
     * - Event bulunamadı
     * - Zorunlu alanlar eksik
     * - Geçersiz UUID formatı
     * 
     * Response: 400 Bad Request
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        String traceId = UUID.randomUUID().toString();
        logger.warn("Illegal argument - TraceId: {}, Message: {}", traceId, ex.getMessage());

        ErrorResponse error = new ErrorResponse(
                "Bad Request",
                ex.getMessage(),
                "BOOKING_BAD_REQUEST",
                traceId
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * IllegalStateException'ları yakalar
     * 
     * Örnekler:
     * - Kapasite doldu
     * - Event yayınlanmadı (PUBLISHED değil)
     * - Duplicate booking (kullanıcı zaten rezervasyon yapmış)
     * - Ödeme başarısız
     * 
     * Response: 409 Conflict (iş kuralı ihlali)
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalState(IllegalStateException ex) {
        String traceId = UUID.randomUUID().toString();
        
        // Set appropriate error code based on message
        String code = "BOOKING_INVALID_STATE";
        String error = "Conflict";
        
        if (ex.getMessage() != null) {
            if (ex.getMessage().contains("capacity") || ex.getMessage().contains("Capacity")) {
                code = "BOOKING_CAPACITY_EXCEEDED";
                error = "Capacity Exceeded";
            } else if (ex.getMessage().contains("published") || ex.getMessage().contains("Published")) {
                code = "BOOKING_EVENT_NOT_PUBLISHED";
                error = "Event Not Published";
            } else if (ex.getMessage().contains("already") || ex.getMessage().contains("duplicate")) {
                code = "BOOKING_DUPLICATE";
                error = "Duplicate Booking";
            } else if (ex.getMessage().contains("payment") || ex.getMessage().contains("Payment")) {
                code = "BOOKING_PAYMENT_ERROR";
                error = "Payment Error";
            } else if (ex.getMessage().contains("processed") || ex.getMessage().contains("processing")) {
                code = "BOOKING_PROCESSING";
                error = "Booking In Progress";
            }
        }

        logger.warn("Illegal state - TraceId: {}, Code: {}, Message: {}", traceId, code, ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                error,
                ex.getMessage(),
                code,
                traceId
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    /**
     * Beklenmeyen tüm exception'ları yakalar (catch-all)
     * 
     * Yukarıdaki handler'lar tarafından yakalanmayan tüm exception'lar buraya düşer
     * 
     * Response: 500 Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralErrors(Exception ex) {
        String traceId = UUID.randomUUID().toString();
        logger.error("Unexpected error - TraceId: {}, Message: {}", traceId, ex.getMessage(), ex);

        ErrorResponse error = new ErrorResponse(
                "Internal Server Error",
                "An unexpected error occurred. Please contact support with trace ID: " + traceId,
                "BOOKING_INTERNAL_ERROR",
                traceId
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}


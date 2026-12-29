package com.northstars.booking.dto;

import java.time.LocalDateTime;

/**
 * Error Response DTO - Tutarlı hata yanıt formatı
 * 
 * Tüm servislerde aynı error response formatını kullanmak için
 * Payment Service ile uyumlu hale getirildi
 * 
 * System Design Draft Section 6.5'te belirtilen format:
 * { "error": "Bad Request", "message": "Capacity exceeded", "code": "BOOKING_CAPACITY_EXCEEDED", "timestamp": "...", "traceId": "..." }
 */
public class ErrorResponse {

    /**
     * Hata kategorisi/türü
     * 
     * Örnek değerler:
     * - "Bad Request" - Geçersiz istek (400)
     * - "Validation Error" - Validasyon hatası (400)
     * - "Conflict" - İş kuralı ihlali (409)
     * - "Not Found" - Kaynak bulunamadı (404)
     * - "Internal Server Error" - Beklenmeyen hata (500)
     * 
     * HTTP status code ile uyumlu hata kategorisi
     */
    private String error;

    /**
     * Detaylı hata mesajı
     * 
     * Kullanıcıya gösterilecek açıklayıcı mesaj
     * Örnek: "Event capacity exceeded for event: evt-001"
     * 
     * Not: Bu mesaj kullanıcıya gösterilir, teknik detaylar içermemelidir
     */
    private String message;

    /**
     * Hata kodu (machine-readable)
     * 
     * Programatik olarak hata türünü belirlemek için kullanılır
     * 
     * Örnek değerler:
     * - "BOOKING_VALIDATION_ERROR" - Validasyon hatası
     * - "BOOKING_BAD_REQUEST" - Geçersiz istek
     * - "BOOKING_CAPACITY_EXCEEDED" - Kapasite doldu
     * - "BOOKING_EVENT_NOT_PUBLISHED" - Event yayınlanmamış
     * - "BOOKING_DUPLICATE" - Duplicate rezervasyon
     * - "BOOKING_PAYMENT_ERROR" - Ödeme hatası
     * - "BOOKING_INTERNAL_ERROR" - Beklenmeyen hata
     * 
     * Kullanım: Frontend'de hata türüne göre farklı işlemler yapılabilir
     */
    private String code;

    /**
     * Hata oluşma zamanı
     * 
     * Timestamp formatında - hatanın ne zaman oluştuğunu gösterir
     * Default constructor'da otomatik olarak LocalDateTime.now() set edilir
     * 
     * Kullanım: Log analizi ve debugging için
     */
    private LocalDateTime timestamp;

    /**
     * Trace ID (unique identifier)
     * 
     * Her hata için unique bir trace ID oluşturulur (UUID formatında)
     * Bu ID ile log'larda hatayı takip etmek mümkündür
     * 
     * Kullanım:
     * - Log'larda hatayı bulmak için
     * - Support ekibine hata raporu verirken
     * - Distributed tracing için
     * 
     * Örnek: "An unexpected error occurred. Please contact support with trace ID: abc-123-def"
     */
    private String traceId;

    // Default constructor
    public ErrorResponse() {
        this.timestamp = LocalDateTime.now();
    }

    // Constructor without traceId
    public ErrorResponse(String error, String message, String code) {
        this.error = error;
        this.message = message;
        this.code = code;
        this.timestamp = LocalDateTime.now();
    }

    // Full constructor with traceId
    public ErrorResponse(String error, String message, String code, String traceId) {
        this.error = error;
        this.message = message;
        this.code = code;
        this.timestamp = LocalDateTime.now();
        this.traceId = traceId;
    }

    // Getters and Setters
    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }
}


package com.northstars.booking.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

/**
 * BookingRequest DTO - Yeni rezervasyon oluşturma isteği
 * 
 * Bu DTO, kullanıcıdan gelen rezervasyon oluşturma isteğini temsil eder
 * Controller'dan Service katmanına veri taşımak için kullanılır
 * 
 * Önemli notlar:
 * - eventId zorunludur (@NotBlank validation)
 * - userId opsiyoneldir (JWT header'dan da gelebilir)
 * - BookingController, X-User-Id header'ını öncelikli olarak kullanır
 */
public class BookingRequest {

    /**
     * Rezervasyon yapılacak event ID'si
     * 
     * Zorunlu alan - @NotBlank validation ile kontrol edilir
     * Boş veya null gelirse validation hatası oluşur (400 Bad Request)
     */
    @NotBlank(message = "Event ID is required")
    private String eventId;

    /**
     * Rezervasyon yapan kullanıcı ID'si
     * 
     * Opsiyonel alan - iki kaynaktan gelebilir:
     * 1. X-User-Id header'ı (API Gateway'den JWT'den extract edilmiş - ÖNCELİKLİ)
     * 2. Request body'den (fallback - geriye dönük uyumluluk için)
     * 
     * BookingController'da öncelik sırası:
     * - Header'dan gelen userId > Request body'den gelen userId
     * 
     * Güvenlik: API Gateway JWT'yi validate edip X-User-Id header'ını set eder
     * Bu sayede kullanıcı kendi ID'sini değiştiremez
     */
    private UUID userId;

    // Default constructor
    public BookingRequest() {
    }

    // Full constructor
    public BookingRequest(String eventId, UUID userId) {
        this.eventId = eventId;
        this.userId = userId;
    }

    // Getters and Setters
    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }
}

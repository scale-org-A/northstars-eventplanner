package com.northstars.booking.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * BookingResponse DTO - Rezervasyon bilgilerini döndürmek için
 * 
 * Bu DTO, Service katmanından Controller'a rezervasyon bilgilerini taşımak için kullanılır
 * API response'larında kullanıcıya döndürülen veri formatını tanımlar
 * 
 * Kullanım yerleri:
 * - GET /bookings/{id} - Tek rezervasyon detayı
 * - GET /bookings?userId=... - Kullanıcının rezervasyonları listesi
 * - POST /bookings - Yeni oluşturulan rezervasyon
 * - POST /bookings/{id}/confirm - Onaylanan rezervasyon
 * - POST /bookings/{id}/cancel - İptal edilen rezervasyon
 */
public class BookingResponse {

    /**
     * Rezervasyon ID'si (UUID formatında)
     * 
     * Her rezervasyon için unique identifier
     * PostgreSQL'de otomatik generate edilir
     */
    private UUID id;

    /**
     * Rezervasyon yapan kullanıcı ID'si
     * 
     * User Service'deki kullanıcıya referans
     */
    private UUID userId;

    /**
     * Rezervasyon yapılan event ID'si
     * 
     * Event Catalog Service'deki event'e referans
     * String formatında (MongoDB'deki event ID formatı)
     */
    private String eventId;

    /**
     * Rezervasyon durumu
     * 
     * Olası değerler:
     * - PENDING: Rezervasyon oluşturuldu, ödeme bekleniyor
     * - CONFIRMED: Ödeme başarılı, rezervasyon onaylandı
     * - CANCELED: Rezervasyon iptal edildi
     * - EXPIRED: TTL süresi doldu, rezervasyon geçersiz
     */
    private String status;

    /**
     * Ödeme ID'si (opsiyonel)
     * 
     * Ödeme işlemi tamamlandığında set edilir
     * Payment Service'deki ödeme kaydına referans
     * null olabilir (henüz ödeme yapılmamışsa)
     */
    private UUID paymentId;

    /**
     * Rezervasyon oluşturulma zamanı
     * 
     * Timestamp formatında - rezervasyonun ne zaman yapıldığını gösterir
     * TTL (Time To Live) hesaplamaları için kullanılır
     */
    private LocalDateTime createdAt;

    // Default constructor
    public BookingResponse() {
    }

    // Full constructor
    public BookingResponse(UUID id, UUID userId, String eventId, String status,
                          UUID paymentId, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.eventId = eventId;
        this.status = status;
        this.paymentId = paymentId;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public UUID getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(UUID paymentId) {
        this.paymentId = paymentId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

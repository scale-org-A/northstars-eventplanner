package com.northstars.booking.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Booking Entity - Rezervasyon verilerini temsil eden JPA entity
 * 
 * Bu entity PostgreSQL'deki "bookings" tablosuna map edilir
 * 
 * Önemli özellikler:
 * - UNIQUE constraint: Aynı kullanıcı aynı event için sadece bir aktif rezervasyon yapabilir
 * - Status: PENDING, CONFIRMED, CANCELED, EXPIRED
 * - Payment ID: Ödeme işlemi tamamlandığında set edilir
 */
@Entity
@Table(name = "bookings", 
       uniqueConstraints = {
           @UniqueConstraint(
               name = "uk_user_event_active",
               columnNames = {"user_id", "event_id"}
               // Not: Bu constraint aynı kullanıcının aynı event için duplicate rezervasyon yapmasını önler
               // Application logic CANCELED/EXPIRED rezervasyonları filtreler
           )
       })
public class Booking {

    /**
     * Rezervasyon ID'si (Primary Key)
     * 
     * @Id: JPA primary key annotation'ı
     * @GeneratedValue: UUID otomatik generate edilir (PostgreSQL UUID tipi)
     * 
     * Her rezervasyon için unique identifier
     * PostgreSQL'de UUID tipinde saklanır
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)  // UUID otomatik generate edilir
    private UUID id;

    /**
     * Rezervasyon yapan kullanıcı ID'si
     * 
     * @Column: PostgreSQL'deki "user_id" kolonuna map edilir
     * nullable = false: Zorunlu alan - her rezervasyonun bir kullanıcısı olmalı
     * 
     * User Service'deki kullanıcıya referans
     * API Gateway'den gelen X-User-Id header'ından veya request body'den alınır
     */
    @Column(name = "user_id", nullable = false)  // Rezervasyon yapan kullanıcı ID'si
    private UUID userId;

    /**
     * Rezervasyon yapılan event ID'si
     * 
     * @Column: PostgreSQL'deki "event_id" kolonuna map edilir
     * nullable = false: Zorunlu alan - her rezervasyonun bir event'i olmalı
     * length = 64: String uzunluk limiti (MongoDB'deki event ID formatı için)
     * 
     * Event Catalog Service'deki event'e referans
     * String formatında (MongoDB'deki event ID formatı)
     */
    @Column(name = "event_id", nullable = false, length = 64)  // Rezervasyon yapılan event ID'si
    private String eventId;

    /**
     * Rezervasyon durumu
     * 
     * @Column: PostgreSQL'deki "status" kolonuna map edilir
     * length = 32: String uzunluk limiti
     * nullable = false: Zorunlu alan
     * default = "PENDING": Yeni rezervasyonlar PENDING durumunda başlar
     * 
     * Olası değerler:
     * - PENDING: Rezervasyon oluşturuldu, ödeme bekleniyor (TTL süresi var)
     * - CONFIRMED: Ödeme başarılı, rezervasyon onaylandı (kapasite azaltıldı)
     * - CANCELED: Rezervasyon iptal edildi (CONFIRMED ise kapasite artırıldı)
     * - EXPIRED: TTL süresi doldu, rezervasyon geçersiz (scheduler tarafından)
     * 
     * Status değişiklikleri:
     * - PENDING → CONFIRMED: confirmBooking() veya handlePaymentCallback()
     * - PENDING → EXPIRED: BookingExpirationScheduler (TTL doldu)
     * - PENDING/CONFIRMED → CANCELED: cancelBooking()
     */
    @Column(length = 32, nullable = false)
    private String status = "PENDING"; // Rezervasyon durumu: PENDING, CONFIRMED, CANCELED, EXPIRED

    /**
     * Ödeme ID'si (opsiyonel)
     * 
     * @Column: PostgreSQL'deki "payment_id" kolonuna map edilir
     * nullable = true: Opsiyonel alan - ödeme henüz yapılmamışsa null olabilir
     * 
     * Payment Service'deki ödeme kaydına referans
     * Ödeme işlemi tamamlandığında set edilir
     * 
     * Kullanım:
     * - confirmBooking() metodunda ödeme durumunu kontrol etmek için
     * - handlePaymentCallback() metodunda callback'ten gelen paymentId ile set edilir
     */
    @Column(name = "payment_id")
    private UUID paymentId;  // Ödeme işlemi tamamlandığında set edilir (opsiyonel)

    /**
     * Rezervasyon oluşturulma zamanı
     * 
     * @Column: PostgreSQL'deki "created_at" kolonuna map edilir
     * nullable = false: Zorunlu alan - her rezervasyonun oluşturulma zamanı kaydedilir
     * 
     * Kullanım yerleri:
     * - BookingExpirationScheduler: TTL hesaplamaları için (createdAt + TTL)
     * - Raporlama ve analiz işlemleri
     * - Audit trail (kim ne zaman rezervasyon yaptı)
     */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;  // Rezervasyon oluşturulma zamanı

    /**
     * Rezervasyon güncellenme zamanı
     * 
     * @Column: PostgreSQL'deki "updated_at" kolonuna map edilir
     * nullable = true: Opsiyonel alan - ilk oluşturulduğunda null olabilir
     * 
     * Kullanım:
     * - Status değiştiğinde otomatik güncellenir (setStatus() metodunda)
     * - Rezervasyonun ne zaman güncellendiğini takip etmek için
     * 
     * Not: setStatus() metodu çağrıldığında otomatik olarak updatedAt = LocalDateTime.now() yapılır
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;  // Rezervasyon güncellenme zamanı (status değiştiğinde)

    // Default constructor for JPA
    public Booking() {
        this.createdAt = LocalDateTime.now();
    }

    // Constructor for creating new booking
    public Booking(UUID userId, String eventId) {
        this.userId = userId;
        this.eventId = eventId;
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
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
        this.updatedAt = LocalDateTime.now();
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

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

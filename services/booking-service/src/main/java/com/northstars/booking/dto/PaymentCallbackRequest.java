package com.northstars.booking.dto;

import java.util.UUID;

/**
 * PaymentCallbackRequest DTO - Payment Service'den gelen ödeme callback'i
 * 
 * Bu DTO, Payment Service'in Booking Service'e gönderdiği asenkron callback'i temsil eder
 * 
 * İş akışı:
 * 1. Kullanıcı ödeme yapar (Payment Service'e)
 * 2. Payment Service ödemeyi işler (SUCCEEDED veya FAILED)
 * 3. Payment Service, Booking Service'e callback gönderir (asenkron)
 * 4. Booking Service callback'i alır ve rezervasyonu günceller
 * 
 * Kullanım yeri:
 * - POST /bookings/internal/{bookingId}/payment-callback endpoint'i
 * - BookingService.handlePaymentCallback() metodu
 * 
 * Not: Bu bir internal endpoint - sadece Payment Service tarafından çağrılır
 */
public class PaymentCallbackRequest {

    /**
     * Ödeme ID'si
     * 
     * Payment Service'deki ödeme kaydının ID'si
     * Booking entity'sine paymentId olarak kaydedilir
     */
    private UUID paymentId;

    /**
     * Ödeme durumu
     * 
     * Olası değerler:
     * - SUCCEEDED: Ödeme başarılı - rezervasyon otomatik CONFIRMED yapılır
     * - FAILED: Ödeme başarısız - rezervasyon PENDING kalır (TTL sonunda expire olur)
     * 
     * SUCCEEDED durumunda:
     * - Booking status → CONFIRMED
     * - Event capacity → decrement (1 azaltılır)
     * - Redis seat hold → release (silinir)
     */
    private String status; // SUCCEEDED or FAILED

    // Default constructor
    public PaymentCallbackRequest() {
    }

    // Full constructor
    public PaymentCallbackRequest(UUID paymentId, String status) {
        this.paymentId = paymentId;
        this.status = status;
    }

    // Getters and Setters
    public UUID getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(UUID paymentId) {
        this.paymentId = paymentId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

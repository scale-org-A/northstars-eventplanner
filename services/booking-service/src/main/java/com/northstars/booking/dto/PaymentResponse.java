package com.northstars.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * PaymentResponse DTO - Payment Service'den gelen ödeme bilgileri
 * 
 * Bu DTO, Payment Service'den ödeme bilgilerini almak için kullanılır
 * Feign client (PaymentServiceClient) üzerinden Payment Service'e çağrı yapıldığında dönen veri formatı
 * 
 * Kullanım yerleri:
 * - BookingService.confirmBooking() - Ödeme durumunu doğrulamak için
 * - PaymentServiceClient.getPaymentById() - Payment ID ile ödeme bilgisi almak
 * - PaymentServiceClient.getPaymentByBookingId() - Booking ID ile ödeme bilgisi almak
 * 
 * Önemli: Bu DTO, Payment Service'in API response formatını temsil eder
 */
public class PaymentResponse {

    /**
     * Ödeme ID'si (UUID formatında)
     * 
     * Payment Service'deki ödeme kaydının unique identifier'ı
     */
    private UUID id;

    /**
     * Rezervasyon ID'si
     * 
     * Bu ödemenin hangi rezervasyon için yapıldığını gösterir
     * Booking entity'sindeki paymentId ile eşleşir
     */
    private UUID bookingId;

    /**
     * Ödeme tutarı
     * 
     * BigDecimal kullanılmasının nedeni: Para birimi hesaplamalarında precision kaybını önlemek
     * Double/Float yerine BigDecimal kullanılır (finansal hesaplamalar için best practice)
     */
    private BigDecimal amount;

    /**
     * Para birimi
     * 
     * Örnek değerler: TRY, USD, EUR
     * Default: TRY (application.yml'de tanımlı)
     */
    private String currency;

    /**
     * Ödeme durumu
     * 
     * Olası değerler:
     * - PENDING: Ödeme işleniyor
     * - SUCCEEDED: Ödeme başarılı
     * - FAILED: Ödeme başarısız
     * - REFUNDED: Ödeme iade edildi
     * 
     * Booking Service için önemli: Sadece SUCCEEDED durumundaki ödemeler rezervasyonu onaylar
     */
    private String status;

    /**
     * Ödeme sağlayıcı referansı
     * 
     * Ödeme gateway'inden (stripe, paypal, vb.) dönen referans numarası
     * Stub mode'da: "STUB-{random}" formatında
     */
    private String providerRef;

    /**
     * Ödeme oluşturulma zamanı
     * 
     * Timestamp formatında - ödemenin ne zaman yapıldığını gösterir
     */
    private LocalDateTime createdAt;

    // Default constructor
    public PaymentResponse() {
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getBookingId() {
        return bookingId;
    }

    public void setBookingId(UUID bookingId) {
        this.bookingId = bookingId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getProviderRef() {
        return providerRef;
    }

    public void setProviderRef(String providerRef) {
        this.providerRef = providerRef;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

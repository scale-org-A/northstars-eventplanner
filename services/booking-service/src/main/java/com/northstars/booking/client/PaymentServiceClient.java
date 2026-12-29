package com.northstars.booking.client;

import com.northstars.booking.dto.PaymentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

/**
 * Payment Service Feign Client
 * 
 * Bu interface, Payment Service ile iletişim kurmak için kullanılır
 * Spring Cloud OpenFeign kullanarak REST API çağrıları yapar
 * 
 * Feign Client nasıl çalışır:
 * 1. Spring Boot başlangıcında bu interface'i implement eden bir proxy oluşturur
 * 2. Bu proxy, metod çağrılarını HTTP REST request'lere çevirir
 * 3. Service discovery (Eureka) kullanıyorsa, service name'den URL'i bulur
 * 4. Direkt URL belirtilmişse, o URL'i kullanır
 * 
 * Kullanım amaçları:
 * - Rezervasyon onaylanırken ödeme durumunu doğrulama (confirmBooking)
 * - Ödeme bilgilerini sorgulama (paymentId veya bookingId ile)
 * 
 * @FeignClient annotation parametreleri:
 * - name: Eureka service name (service discovery için)
 * - url: Direkt URL (opsiyonel, Eureka yoksa kullanılır)
 *        application.yml'den okunur: spring.cloud.openfeign.client.config.payment-service.url
 * 
 * Not: Service discovery (Eureka) veya direkt URL ile çalışabilir
 */
@FeignClient(name = "payment-service", url = "${spring.cloud.openfeign.client.config.payment-service.url:}")
public interface PaymentServiceClient {

    /**
     * Payment ID'sine göre ödeme bilgilerini getirir
     * 
     * Kullanım yeri:
     * - BookingService.confirmBooking(): Rezervasyon onaylanırken ödeme durumunu kontrol etmek için
     * 
     * Kontrol edilenler:
     * - Ödeme var mı? (404 Not Found → IllegalStateException)
     * - Ödeme durumu SUCCEEDED mi? (değilse → IllegalStateException)
     * 
     * İşlem akışı:
     * 1. Booking entity'den paymentId alınır
     * 2. Payment Service'e çağrı yapılır (bu metod)
     * 3. PaymentResponse döner
     * 4. Status kontrol edilir (SUCCEEDED olmalı)
     * 5. Eğer SUCCEEDED ise, rezervasyon CONFIRMED yapılır
     * 
     * HTTP Method: GET
     * Endpoint: /payments/{id}
     * 
     * @param paymentId Ödeme ID'si (UUID formatında)
     * @return Ödeme bilgileri (id, status, amount, currency, vb.) - PaymentResponse DTO formatında
     * @throws FeignException Ödeme bulunamazsa veya servis erişilemezse exception fırlatır
     */
    @GetMapping("/payments/{id}")
    PaymentResponse getPaymentById(@PathVariable("id") UUID paymentId);

    /**
     * Booking ID'sine göre ödeme bilgilerini getirir
     * 
     * Alternatif yöntem: Payment ID bilinmiyorsa, booking ID ile ödeme bulunabilir
     * 
     * Kullanım senaryosu:
     * - Booking entity'de paymentId set edilmemişse
     * - Booking ID ile ödeme kaydı bulunabilir
     * - Payment Service'de bookingId ile ödeme kaydı tutulur
     * 
     * HTTP Method: GET
     * Endpoint: /payments/booking/{bookingId}
     * 
     * @param bookingId Rezervasyon ID'si (UUID formatında)
     * @return Ödeme bilgileri (varsa) - PaymentResponse DTO formatında
     * @throws FeignException Ödeme bulunamazsa veya servis erişilemezse exception fırlatır
     */
    @GetMapping("/payments/booking/{bookingId}")
    PaymentResponse getPaymentByBookingId(@PathVariable("bookingId") UUID bookingId);
}

package com.northstars.booking.client;

import com.northstars.booking.dto.EventResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Event Catalog Service Feign Client
 * 
 * Bu interface, Event Catalog Service ile iletişim kurmak için kullanılır
 * Spring Cloud OpenFeign kullanarak REST API çağrıları yapar
 * 
 * Feign Client nasıl çalışır:
 * 1. Spring Boot başlangıcında bu interface'i implement eden bir proxy oluşturur
 * 2. Bu proxy, metod çağrılarını HTTP REST request'lere çevirir
 * 3. Service discovery (Eureka) kullanıyorsa, service name'den URL'i bulur
 * 4. Direkt URL belirtilmişse, o URL'i kullanır
 * 
 * Kullanım amaçları:
 * - Event bilgilerini doğrulama (var mı, yayınlanmış mı, kapasite var mı)
 * - Rezervasyon onaylandığında kapasiteyi azaltma (decrementCapacity)
 * - Rezervasyon iptal edildiğinde kapasiteyi artırma (incrementCapacity)
 * - Event availability bilgilerini almak (getEventAvailability için)
 * 
 * @FeignClient annotation parametreleri:
 * - name: Eureka service name (service discovery için)
 * - url: Direkt URL (opsiyonel, Eureka yoksa kullanılır)
 *        application.yml'den okunur: spring.cloud.openfeign.client.config.event-catalog-service.url
 * 
 * Not: Service discovery (Eureka) veya direkt URL ile çalışabilir
 *      Eğer Eureka kullanılıyorsa, name parametresi yeterli
 *      Eğer Eureka yoksa, url parametresi ile direkt URL belirtilmeli
 */
@FeignClient(name = "event-catalog-service", url = "${spring.cloud.openfeign.client.config.event-catalog-service.url:}")
public interface EventCatalogServiceClient {

    /**
     * Event ID'sine göre event bilgilerini getirir
     * 
     * Kullanım yerleri:
     * - BookingService.createBooking(): Rezervasyon oluşturulmadan önce event'in varlığını ve durumunu kontrol etmek için
     * - BookingService.getEventAvailability(): Event'in totalCapacity bilgisini almak için
     * 
     * Kontrol edilenler:
     * - Event var mı? (404 Not Found → IllegalArgumentException)
     * - Event PUBLISHED durumunda mı? (değilse → IllegalStateException)
     * - Event'in kapasitesi var mı? (capacity > 0 kontrolü)
     * 
     * HTTP Method: GET
     * Endpoint: /api/events/{id}
     * 
     * @param eventId Event ID'si (String formatında - MongoDB'deki event ID formatı)
     * @return Event bilgileri (id, title, capacity, status, vb.) - EventResponse DTO formatında
     * @throws FeignException Event bulunamazsa veya servis erişilemezse exception fırlatır
     */
    @GetMapping("/api/events/{id}")
    EventResponse getEventById(@PathVariable("id") String eventId);

    /**
     * Event kapasitesini 1 azaltır (atomic operation olmalı)
     * 
     * Kullanım yerleri:
     * - BookingService.confirmBooking(): Rezervasyon manuel onaylandığında
     * - BookingService.handlePaymentCallback(): Payment callback geldiğinde (otomatik onay)
     * 
     * İşlem mantığı:
     * - Event Catalog Service'de MongoDB $inc operasyonu ile kapasite 1 azaltılır
     * - Bu işlem atomic olmalı (race condition'ları önlemek için)
     * - Booking Service'de retry mekanizması var (decrementCapacityWithRetry)
     * 
     * Önemli notlar:
     * - Bu bir internal endpoint - sadece diğer servisler (Booking Service) tarafından çağrılır
     * - Normal kullanıcılar bu endpoint'i çağıramaz (/internal/ prefix'i ile korunur)
     * - Event Catalog Service'de atomic operation kullanılmalı (MongoDB $inc)
     * - Retry mekanizması Booking Service tarafında (3 deneme, exponential backoff)
     * 
     * HTTP Method: POST
     * Endpoint: /api/events/internal/{id}/decrement-capacity
     * 
     * @param eventId Event ID'si (kapasitesi azaltılacak event)
     * @return Güncellenmiş event bilgileri (yeni capacity değeri ile)
     * @throws FeignException Event bulunamazsa veya kapasite 0 ise exception fırlatır
     */
    @PostMapping("/api/events/internal/{id}/decrement-capacity")
    EventResponse decrementCapacity(@PathVariable("id") String eventId);

    /**
     * Event kapasitesini 1 artırır
     * 
     * Kullanım yeri:
     * - BookingService.cancelBooking(): CONFIRMED bir rezervasyon iptal edildiğinde
     * 
     * İşlem mantığı:
     * - Sadece CONFIRMED rezervasyonlar iptal edildiğinde çağrılır
     * - Çünkü CONFIRMED rezervasyonlar kapasiteyi azaltmıştı (decrementCapacity ile)
     * - PENDING rezervasyonlar iptal edildiğinde çağrılmaz (kapasite zaten azaltılmamıştı)
     * 
     * Önemli notlar:
     * - Bu bir internal endpoint - sadece diğer servisler (Booking Service) tarafından çağrılır
     * - Normal kullanıcılar bu endpoint'i çağıramaz (/internal/ prefix'i ile korunur)
     * - Event Catalog Service'de MongoDB $inc operasyonu ile kapasite 1 artırılır
     * - Şu anda retry mekanizması yok (opsiyonel olarak eklenebilir)
     * 
     * HTTP Method: POST
     * Endpoint: /api/events/internal/{id}/increment-capacity
     * 
     * @param eventId Event ID'si (kapasitesi artırılacak event)
     * @return Güncellenmiş event bilgileri (yeni capacity değeri ile)
     * @throws FeignException Event bulunamazsa exception fırlatır
     */
    @PostMapping("/api/events/internal/{id}/increment-capacity")
    EventResponse incrementCapacity(@PathVariable("id") String eventId);
}

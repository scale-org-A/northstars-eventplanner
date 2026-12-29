package com.northstars.booking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Booking Service Application - Rezervasyon yönetimi mikroservisi
 * 
 * Bu sınıf Spring Boot uygulamasının ana entry point'idir
 * 
 * @SpringBootApplication: Spring Boot'un otomatik konfigürasyonunu etkinleştirir
 *                        (component scan, auto-configuration, property support)
 * 
 * @EnableFeignClients: OpenFeign client'larını etkinleştirir
 *                     - EventCatalogServiceClient ve PaymentServiceClient kullanımı için gerekli
 *                     - Diğer mikroservislere REST API çağrıları yapmak için
 * 
 * @EnableAsync: Asenkron metod çalıştırmayı etkinleştirir
 *              - Payment callback'lerin asenkron işlenmesi için kullanılır
 *              - @Async annotation'ı ile işaretlenmiş metodlar için gerekli
 * 
 * @EnableScheduling: Scheduled task'ları etkinleştirir
 *                   - BookingExpirationScheduler'ın periyodik çalışması için gerekli
 *                   - Eski PENDING rezervasyonları otomatik expire etmek için
 */
@SpringBootApplication
@EnableFeignClients  // Feign client'ları kullanabilmek için (EventCatalogServiceClient, PaymentServiceClient)
@EnableAsync  // Asenkron metod çalıştırmak için (@Async annotation'ları için)
@EnableScheduling  // Scheduled task'ları çalıştırmak için (BookingExpirationScheduler için)
public class BookingServiceApplication {
    
    /**
     * Uygulamanın başlangıç noktası
     * Spring Boot uygulamasını başlatır ve tüm bean'leri initialize eder
     * 
     * @param args Komut satırı argümanları
     */
    public static void main(String[] args) {
        SpringApplication.run(BookingServiceApplication.class, args);
    }
}
